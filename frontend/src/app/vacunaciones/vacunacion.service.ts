import { HttpClient } from '@angular/common/http';
import { entorno } from '../../environments/entorno';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface DatosVacunacion {
  idMascota: number | null;
  idVacuna: number | null;
  fechaAplicacion: string;
  proximaDosis: string | null;
  lote: string | null;
  observaciones: string | null;
}

export interface Vacunacion extends DatosVacunacion {
  idVacunacion: number;
  mascota: string;
  vacuna: string;
  veterinario: string;
}

@Injectable({ providedIn: 'root' })
export class VacunacionService {
  private readonly apiUrl = entorno.urlApi + '/vacunaciones';

  constructor(private http: HttpClient) {}

  listar(): Observable<Vacunacion[]> {
    return this.http.get<Vacunacion[]>(this.apiUrl);
  }

  registrar(datos: DatosVacunacion): Observable<Vacunacion> {
    return this.http.post<Vacunacion>(this.apiUrl, datos);
  }
}
