import { HttpClient } from '@angular/common/http';
import { entorno } from '../../environments/entorno';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface DatosProducto {
  codigo: string;
  nombre: string;
  descripcion: string | null;
  categoria: string | null;
  precio: number | null;
  stock: number | null;
  activo: boolean;
}

export interface Producto extends DatosProducto {
  idProducto: number;
}

@Injectable({ providedIn: 'root' })
export class ProductoService {
  private readonly apiUrl = entorno.urlApi + '/productos';

  constructor(private http: HttpClient) {}

  listar(): Observable<Producto[]> {
    return this.http.get<Producto[]>(this.apiUrl);
  }

  registrar(datos: DatosProducto): Observable<Producto> {
    return this.http.post<Producto>(this.apiUrl, datos);
  }

  actualizar(id: number, datos: DatosProducto): Observable<Producto> {
    return this.http.put<Producto>(this.apiUrl + '/' + id, datos);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(this.apiUrl + '/' + id);
  }
}
