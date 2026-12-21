import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NotaMediaEtiquetasChart } from '../../test/nota-media-etiquetas-chart/nota-media-etiquetas-chart';
import { EvolucionNotas } from '../evolucion-notas/evolucion-notas';
import { PreguntasFalladasChart } from '../../pregunta/preguntas-falladas-chart/preguntas-falladas-chart';

@Component({
  imports: [NotaMediaEtiquetasChart, EvolucionNotas, RouterLink, PreguntasFalladasChart],
  selector: 'app-panel-estadisticas-page',
  styleUrl: './panel-estadisticas-page.css',
  templateUrl: './panel-estadisticas-page.html',
})
export class PanelEstadisticasPage {}