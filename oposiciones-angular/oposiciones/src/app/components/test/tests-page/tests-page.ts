import { Component, signal } from '@angular/core';
import { Test } from '../../../interfaces/test';
import { RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-tests-page',
  styleUrl: './tests-page.css',
  templateUrl: './tests-page.html',
})
export class TestsPage {
  readonly tests = signal<Test[]>([])
}
