import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
export interface Catalogo { id:number; nombre:string }
export interface TrabajadorInput { tallerId:number|null; cargoId:number|null; nombres:string; apellidos:string; dni:string; telefono:string; fechaIngreso:string }
export interface Trabajador extends TrabajadorInput { id:number; cargo:string; activo:boolean }
export interface TarifaInput { prendaId:number|null; operacionId:number|null; precioUnitario:number|null }
export interface Tarifa extends TarifaInput { id:number; prenda:string; operacion:string; activo:boolean }
export interface Produccion {id:number; trabajadorId:number; trabajador:string; prendaOperacion:string; fecha:string; cantidad:number; precioAplicado:number; importe:number; estado:string}
export interface Adelanto {id:number; trabajadorId:number; trabajador:string; fecha:string; monto:number; motivo:string|null; estado:string}
export interface Periodo {trabajadorId:number|null; desde:string; hasta:string}
export interface Desglose extends Periodo {trabajador:string; producciones:Produccion[]; adelantos:Adelanto[]; montoGanado:number; totalAdelantos:number; pagoFinal:number}
export interface Pago {id:number; fechaPago:string; rutaBoleta:string; detalle:Desglose}
export interface Dashboard {trabajadoresActivos:number; produccionPendienteSemana:number; adelantosPendientes:number; siguienteCierre:string; ultimosRegistros:Produccion[]}
@Injectable({providedIn:'root'})
export class ApiService {
  private http=inject(HttpClient);
  get<T>(path:string, params:Record<string,string|number>={}) { return firstValueFrom(this.http.get<T>('/api/'+path,{params})); }
  post<T>(path:string, body:unknown) { return firstValueFrom(this.http.post<T>('/api/'+path,body)); }
  put<T>(path:string, body:unknown) { return firstValueFrom(this.http.put<T>('/api/'+path,body)); }
  patch<T>(path:string, body:unknown) { return firstValueFrom(this.http.patch<T>('/api/'+path,body)); }
  boleta(id:number) { return firstValueFrom(this.http.get(`/api/pagos/${id}/boleta`,{responseType:'blob'})); }
}
