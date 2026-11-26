import { HttpClient } from '@angular/common/http';
import { entorno } from '../../environments/entorno';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface DatosAtencion {
  idMascota: number | null;
  idCita: number | null;
  peso: number | null;
  diagnostico: string;
  tratamiento: string | null;
  observaciones: string | null;
}

export interface Atencion extends DatosAtencion {
  idAtencion: number;
  fechaAtencion: string;
  mascota: string;
  veterinario: string;
}

@Injectable({ providedIn: 'root' })
export class AtencionService {
  private readonly apiUrl = entorno.urlApi + '/atenciones';

  constructor(private http: HttpClient) {}

  listar(): Observable<Atencion[]> {
    return this.http.get<Atencion[]>(this.apiUrl);
  }

  registrar(datos: DatosAtencion): Observable<Atencion> {
    return this.http.post<Atencion>(this.apiUrl, datos);
  }
}
