import { Service } from '@angular/core';
import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { EMPTY, Observable, Subject, Subscription, catchError, map, of, tap } from 'rxjs';
import { Direction, DomainEventDto, GameStateDto, HudDto, MazeSummaryDto,
         MoveResponse, StartGameRequest } from '../models/game-model';
import { environment } from '../../environments/environment';


@Service()
export class GameService {
     private http = inject(HttpClient);

     private api = environment.apiUrl;

     readonly state = signal<GameStateDto | null>(null);
     readonly hud = signal<HudDto | null>(null);
     readonly error = signal<string | null>(null);
     readonly playerName = signal('');
     readonly events$ = new Subject<DomainEventDto>();
     private hudSub?: Subscription; 

     loadMaze(): Observable<MazeSummaryDto[]>
     {
          return this.http.get<MazeSummaryDto[]>(`${this.api}/mazes`).pipe(catchError(e => this.fail(e)));
     }

     startGame(req: StartGameRequest): Observable<GameStateDto>
     {
          const prevId = this.state()?.gameId;
          if (prevId) this.deleteGame(prevId).subscribe();

          this.playerName.set(req.playerName);
          return this.http.post<GameStateDto>(`${this.api}/games`, req)
          .pipe(tap(s => this.apply(s)), catchError(e => this.fail(e)));
     }

     deleteGame(id: string): Observable<void> {
          return this.http.delete<void>(`${this.api}/games/${id}`).pipe(catchError(() => EMPTY));
     }

     clearGame() {
          this.playerName.set('');
          this.error.set(null);
          this.state.set(null);
          this.hud.set(null);
          const id = this.state()?.gameId;
          if (id) this.deleteGame(id).subscribe();
          sessionStorage.removeItem('gameId');
          sessionStorage.removeItem('playerName');
          this.hudSub?.unsubscribe();
          this.state.set(null);
          this.hud.set(null);
     }

     restoreGame(): Observable<boolean> {
          const id = sessionStorage.getItem('gameId');
          if (!id) return of(false);
          const savedName = sessionStorage.getItem('playerName');
          if (savedName) this.playerName.set(savedName);
          return this.http.get<GameStateDto>(`${this.api}/games/${id}`).pipe(
               tap(s => this.apply(s)),
               map(() => true),
               catchError(() => {
                    sessionStorage.removeItem('gameId');
                    return of(false);
               })
          );
     }

     move(direction : Direction): Observable<MoveResponse>
     {
          const id = this.state()?.gameId;

          if(!id)
               return EMPTY;

          return this.http.post<MoveResponse>(`${this.api}/games/${id}/moves`, { direction })
          .pipe(tap(s =>{this.apply(s.state); s.events.forEach(e => this.events$.next(e));}),
          catchError(e => this.fail(e)));
          
     }

     restart(): Observable<GameStateDto> {
          const id = this.state()?.gameId;
          if (!id) return EMPTY;
          return this.http.post<GameStateDto>(`${this.api}/games/${id}/restart`, {})
               .pipe(tap(s => this.apply(s)), catchError(e => this.fail(e)));
     }

     private apply(s: GameStateDto) {
          this.state.set(s);
          this.error.set(null);
          sessionStorage.setItem('gameId', s.gameId);
          if (this.playerName()) sessionStorage.setItem('playerName', this.playerName());
          this.hudSub?.unsubscribe();
          this.hudSub = this.http.get<HudDto>(`${this.api}/games/${s.gameId}/hud`)
               .subscribe({ next: h => this.hud.set(h), error: e => this.fail(e).subscribe() });
     }

     private fail(e: HttpErrorResponse) {
          const msg = e.error?.message ??
               ({ 400: 'Illegal move.', 404: 'Game not found.', 409: 'The game is already finished.' } as Record<number, string>)[e.status] ??
               'Cannot reach the server.';
          this.error.set(msg);
          return EMPTY;       
     }

}
     