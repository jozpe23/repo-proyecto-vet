import { HttpClient } from '@angular/common/http';
import { entorno } from '../../environments/entorno';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Catalogo } from '../citas/cita.service';

export interface LineaVenta {
  idProducto: number;
  cantidad: number;
}

export interface DetalleVenta extends LineaVenta {
  producto: string;
  precioUnitario: number;
}

export interface ProductoVenta {
  idProducto: number;
  nombre: string;
  precio: number;
  stock: number;
}

export interface Venta {
  idVenta: number;
  usuario: string;
  idPropietario: number | null;
  propietario: string;
  fechaVenta: string;
  total: number;
  estado: 'REGISTRADA' | 'ANULADA';
  detalles: DetalleVenta[];
}

export interface DatosVenta {
  idPropietario: number | null;
  detalles?: LineaVenta[];
  estado?: 'REGISTRADA' | 'ANULADA';
}

export interface CatalogosVenta {
  propietarios: Catalogo[];
  productos: ProductoVenta[];
}

@Injectable({
  providedIn: 'root',
})
export class VentaService {
  private readonly apiUrl = entorno.urlApi + '/ventas';

  constructor(private http: HttpClient) {}

  listarVentas(): Observable<Venta[]> {
    return this.http.get<Venta[]>(this.apiUrl);
  }

  obtenerCatalogos(): Observable<CatalogosVenta> {
    return this.http.get<CatalogosVenta>(`${this.apiUrl}/catalogos`);
  }

  registrarVenta(venta: DatosVenta): Observable<Venta> {
    return this.http.post<Venta>(this.apiUrl, venta);
  }

  actualizarVenta(id: number, venta: DatosVenta): Observable<Venta> {
    return this.http.put<Venta>(`${this.apiUrl}/${id}`, venta);
  }

  anularVenta(id: number): Observable<Venta> {
    return this.actualizarVenta(id, { idPropietario: null, estado: 'ANULADA' });
  }
}
