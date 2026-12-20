import { Component } from '@angular/core';
import { NotaMediaEtiquetasChart } from '../../test/nota-media-etiquetas-chart/nota-media-etiquetas-chart';
import { EvolucionNotas } from '../evolucion-notas/evolucion-notas';

@Component({
  imports: [NotaMediaEtiquetasChart, EvolucionNotas],
  selector: 'app-panel-estadisticas-page',
  styleUrl: './panel-estadisticas-page.css',
  templateUrl: './panel-estadisticas-page.html',
})
export class PanelEstadisticasPage {}
