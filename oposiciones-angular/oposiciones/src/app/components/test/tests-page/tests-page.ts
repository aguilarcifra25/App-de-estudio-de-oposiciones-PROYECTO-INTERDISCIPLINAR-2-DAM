import { Component, signal } from '@angular/core';
import { Test } from '../../../interfaces/test';

@Component({
  imports: [],
  selector: 'app-tests-page',
  styleUrl: './tests-page.css',
  templateUrl: './tests-page.html',
})
export class TestsPage {
  readonly tests = signal<Test[]>([])
}
