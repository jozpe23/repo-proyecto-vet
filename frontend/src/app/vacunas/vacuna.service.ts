import { HttpClient } from '@angular/common/http';
import { entorno } from '../../environments/entorno';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface DatosVacuna {
  nombre: string;
  descripcion: string | null;
}

export interface Vacuna extends DatosVacuna {
  idVacuna: number;
}

@Injectable({ providedIn: 'root' })
export class VacunaService {
  private readonly apiUrl = entorno.urlApi + '/vacunas';

  constructor(private http: HttpClient) {}

  listar(): Observable<Vacuna[]> {
    return this.http.get<Vacuna[]>(this.apiUrl);
  }

  registrar(datos: DatosVacuna): Observable<Vacuna> {
    return this.http.post<Vacuna>(this.apiUrl, datos);
  }

  actualizar(id: number, datos: DatosVacuna): Observable<Vacuna> {
    return this.http.put<Vacuna>(this.apiUrl + '/' + id, datos);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(this.apiUrl + '/' + id);
  }
}
