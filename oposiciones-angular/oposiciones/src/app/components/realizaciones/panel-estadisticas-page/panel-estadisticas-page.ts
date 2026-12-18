import { Component } from '@angular/core';
import { NotaMediaEtiquetasChart } from '../../test/nota-media-etiquetas-chart/nota-media-etiquetas-chart';
import { PreguntasFalladasChart } from '../../pregunta/preguntas-falladas-chart/preguntas-falladas-chart';

@Component({
  imports: [NotaMediaEtiquetasChart, PreguntasFalladasChart],
  selector: 'app-panel-estadisticas-page',
  styleUrl: './panel-estadisticas-page.css',
  templateUrl: './panel-estadisticas-page.html',
})
export class PanelEstadisticasPage {}