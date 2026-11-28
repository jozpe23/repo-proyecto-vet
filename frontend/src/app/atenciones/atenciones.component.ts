import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DatosAtencion, Atencion, AtencionService } from './atencion.service';
import { Mascota, MascotaService } from '../mascotas/mascota.service';
import { Cita, CitaService } from '../citas/cita.service';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-atenciones',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './atenciones.component.html',
})
export class AtencionesComponent implements OnInit {
  private servicio = inject(AtencionService);
  private detectorCambios = inject(ChangeDetectorRef);
  private servicioMascota = inject(MascotaService);
  mascotas: Mascota[] = [];
  private servicioCita = inject(CitaService);
  citas: Cita[] = [];
  registros: Atencion[] = [];
  estaGuardando = false;
  mensajeError = '';
  mensajeExito = '';
  filtroMascota = new FormControl<number | null>(null);

  get registrosVisibles(): Atencion[] {
    const idMascota = this.filtroMascota.value;
    return idMascota === null
      ? this.registros
      : this.registros.filter((registro) => registro.idMascota === idMascota);
  }

  formulario = new FormGroup({
    idMascota: new FormControl<number | null>(null, { validators: [Validators.required] }),
    idCita: new FormControl<number | null>(null),
    peso: new FormControl<number | null>(null, {
      validators: [Validators.min(0.01)],
    }),
    diagnostico: new FormControl<string>('', {
      nonNullable: true,
      validators: [Validators.required],
    }),
    tratamiento: new FormControl<string | null>(null),
    observaciones: new FormControl<string | null>(null),
  });

  private ruta = inject(ActivatedRoute);
  ngOnInit(): void {
    this.cargar();
    this.servicioMascota.listar().subscribe({
      next: (registros) => {
        this.mascotas = registros;
        this.detectorCambios.detectChanges();
      },
      error: (error) => this.mostrarError(error),
    });
    this.servicioCita.listarCitas().subscribe({
      next: (registros) => {
        this.citas = registros.filter(
          (cita) => cita.estado === 'PENDIENTE' || cita.estado === 'CONFIRMADA',
        );
        const idCita = Number(this.ruta.snapshot.queryParamMap.get('cita'));
        const cita = this.citas.find((registro) => registro.idCita === idCita);
        if (cita) {
          this.formulario.patchValue({ idCita: cita.idCita, idMascota: cita.idMascota });
        }
        this.detectorCambios.detectChanges();
      },
      error: (error) => this.mostrarError(error),
    });
  }

  cargar(): void {
    this.servicio.listar().subscribe({
      next: (registros) => {
        this.registros = registros;
        this.detectorCambios.detectChanges();
      },
      error: (error) => this.mostrarError(error),
    });
  }

  guardar(): void {
    this.mensajeError = '';
    this.mensajeExito = '';
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      this.mensajeError = 'Revisa los campos del formulario.';
      return;
    }
    this.estaGuardando = true;
    const datos: DatosAtencion = this.formulario.getRawValue();
    this.servicio.registrar(datos).subscribe({
      next: () => {
        this.estaGuardando = false;
        this.mensajeExito = 'Registro guardado correctamente.';
        this.limpiarFormulario();
        this.cargar();
      },
      error: (error) => {
        this.estaGuardando = false;
        this.mostrarError(error);
      },
    });
  }

  limpiarFormulario(): void {
    this.formulario.reset();
  }

  private mostrarError(error: HttpErrorResponse): void {
    this.mensajeError = error.error?.error || 'No fue posible completar la operación.';
    this.detectorCambios.detectChanges();
  }
}
