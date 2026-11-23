import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { LEVELSELECT } from './components/level-select/level-select';

@Component({
  imports: [RouterOutlet, LEVELSELECT],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  protected readonly title = signal('frontend');
}
