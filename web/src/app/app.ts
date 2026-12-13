import { Component } from '@angular/core';
import { Analyzer } from './features/analyzer/analyzer';

@Component({
  selector: 'app-root',
  imports: [Analyzer],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {}
