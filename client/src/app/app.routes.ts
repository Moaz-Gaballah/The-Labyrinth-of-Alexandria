import { Routes } from '@angular/router';
import { LEVELSELECT } from './components/level-select/level-select';
import { MAZEBOARD } from './components/maze-board/maze-board';
import { GAMEOVER } from './components/game-over/game-over';

export const routes: Routes = [
     {path: '', component: LEVELSELECT, title:"level select"},
     {path: 'game', component:MAZEBOARD, title: "Game"},
     {path: 'game-over', component: GAMEOVER, title:"Game Over"},
     {path: '**', redirectTo: ''},
];
