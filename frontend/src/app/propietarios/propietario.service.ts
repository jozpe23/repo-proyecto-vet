import { HttpClient } from '@angular/common/http';
import { entorno } from '../../environments/entorno';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface DatosPropietario {
  nombre: string;
  apellido: string;
  documento: string | null;
  telefono: string;
  correo: string | null;
  direccion: string | null;
}

export interface Propietario extends DatosPropietario {
  idPropietario: number;
}

@Injectable({ providedIn: 'root' })
export class PropietarioService {
  private readonly apiUrl = entorno.urlApi + '/propietarios';

  constructor(private http: HttpClient) {}

  listar(): Observable<Propietario[]> {
    return this.http.get<Propietario[]>(this.apiUrl);
  }

  registrar(datos: DatosPropietario): Observable<Propietario> {
    return this.http.post<Propietario>(this.apiUrl, datos);
  }

  actualizar(id: number, datos: DatosPropietario): Observable<Propietario> {
    return this.http.put<Propietario>(this.apiUrl + '/' + id, datos);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(this.apiUrl + '/' + id);
  }
}
