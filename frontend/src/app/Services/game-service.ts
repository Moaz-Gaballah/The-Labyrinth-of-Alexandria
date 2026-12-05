import { Service } from '@angular/core';
import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { EMPTY, Observable, Subject, Subscription, catchError, tap } from 'rxjs';
import { Direction, DomainEventDto, GameStateDto, HudDto, MazeSummaryDto,
         MoveResponse, StartGameRequest } from '../models/game-model';


@Service()
export class GameService {
     private http = inject(HttpClient);

     private api = 'http://localhost:8080';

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
          this.playerName.set(req.playerName);
          return this.http.post<GameStateDto>(`${this.api}/games`, req)
          .pipe(tap(s => this.apply(s)), catchError(e => this.fail(e)));
     }

     move(dicretion : Direction): Observable<MoveResponse>
     {
          const id = this.state()?.gameId;

          if(!id)
               return EMPTY;

          return this.http.post<MoveResponse>(`${this.api}/games/${id}/moves`, { dicretion })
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
     