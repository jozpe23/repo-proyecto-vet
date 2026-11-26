import { HttpClient } from '@angular/common/http';
import { entorno } from '../../environments/entorno';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface DatosMascota {
  nombre: string;
  especie: string;
  raza: string | null;
  sexo: 'MACHO' | 'HEMBRA' | null;
  fechaNacimiento: string | null;
  peso: number | null;
  estado: 'ACTIVO' | 'INACTIVO';
  idPropietario: number | null;
}

export interface Mascota extends DatosMascota {
  idMascota: number;
  propietario: string;
}

@Injectable({ providedIn: 'root' })
export class MascotaService {
  private readonly apiUrl = entorno.urlApi + '/mascotas';

  constructor(private http: HttpClient) {}

  listar(): Observable<Mascota[]> {
    return this.http.get<Mascota[]>(this.apiUrl);
  }

  registrar(datos: DatosMascota): Observable<Mascota> {
    return this.http.post<Mascota>(this.apiUrl, datos);
  }

  actualizar(id: number, datos: DatosMascota): Observable<Mascota> {
    return this.http.put<Mascota>(this.apiUrl + '/' + id, datos);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(this.apiUrl + '/' + id);
  }
}
