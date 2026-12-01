import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService, Catalogo, Trabajador, TrabajadorInput, Tarifa, TarifaInput, Produccion, Adelanto, Periodo, Desglose, Pago, Dashboard } from './api.service';

type View='inicio'|'trabajadores'|'tarifas'|'produccion'|'adelantos'|'pagos'|'boletas';
// Dates are business dates in Lima, independent of the browser timezone.
function today():string { const p=new Intl.DateTimeFormat('en-CA',{timeZone:'America/Lima',year:'numeric',month:'2-digit',day:'2-digit'}).formatToParts(new Date()); return ['year','month','day'].map(k=>p.find(x=>x.type===k)!.value).join('-'); }
function monday(date:string):string {const d=new Date(date+'T00:00:00Z'); d.setUTCDate(d.getUTCDate()-(d.getUTCDay()+6)%7); return d.toISOString().slice(0,10);}
@Component({selector:'app-root',standalone:true,imports:[CommonModule,FormsModule],templateUrl:'./app.component.html'})
export class AppComponent implements OnInit {
  private api=inject(ApiService);
  nav:{id:View;label:string;icon:string;desc:string}[]=[
    {id:'inicio',label:'Inicio',icon:'⌂',desc:'Resumen de operaciones del taller'},
    {id:'trabajadores',label:'Trabajadores',icon:'♙',desc:'Registro y administración del personal'},
    {id:'tarifas',label:'Tarifas',icon:'▤',desc:'Precios por prenda y operación'},
    {id:'produccion',label:'Producción',icon:'▦',desc:'Registro de unidades producidas al destajo'},
    {id:'adelantos',label:'Adelantos',icon:'↗',desc:'Control de anticipos de remuneración'},
    {id:'pagos',label:'Pagos semanales',icon:'▣',desc:'Vista previa y confirmación de liquidaciones'},
    {id:'boletas',label:'Boletas',icon:'▧',desc:'Historial de pagos y comprobantes PDF'}];
  view:View='inicio'; busy=false; error=''; success=''; connected=false;
  readonly hoy=today(); readonly inicioSemana=monday(this.hoy);
  dashboard:Dashboard|null=null; trabajadores:Trabajador[]=[]; tarifas:Tarifa[]=[];
  talleres:Catalogo[]=[]; cargos:Catalogo[]=[]; prendas:Catalogo[]=[]; operaciones:Catalogo[]=[];
  producciones:Produccion[]=[]; adelantos:Adelanto[]=[]; pagos:Pago[]=[];
  workerEdit:number|null=null; worker:TrabajadorInput=this.emptyWorker();
  tarifaEdit:number|null=null; tarifa:TarifaInput=this.emptyTarifa();
  prod={trabajadorId:null as number|null,tarifaId:null as number|null,fecha:this.hoy,cantidad:null as number|null};
  adel={trabajadorId:null as number|null,fecha:this.hoy,monto:null as number|null,motivo:''};
  prodFilter:Periodo={trabajadorId:null,desde:this.inicioSemana,hasta:this.hoy};
  adelFilter:number|null=null; pagoFilter:number|null=null;
  cierre:Periodo={trabajadorId:null,desde:this.inicioSemana,hasta:this.hoy};
  preview:Desglose|null=null; previewKey=''; confirmed=false; selectedPago:Pago|null=null;
  search='';
  get title(){return this.nav.find(n=>n.id===this.view)!;}
  get activos(){return this.trabajadores.filter(t=>t.activo);}
  get tarifasActivas(){return this.tarifas.filter(t=>t.activo);}
  get filteredWorkers(){const s=this.search.trim().toLowerCase();return this.trabajadores.filter(t=>`${t.nombres} ${t.apellidos} ${t.dni} ${t.cargo}`.toLowerCase().includes(s));}
  get canConfirm(){return !!this.preview && this.previewKey===JSON.stringify(this.cierre) && this.preview.producciones.length>0 && this.preview.pagoFinal>=0 && this.cierre.hasta<=this.hoy && this.confirmed;}
  ngOnInit(){void this.navigate('inicio');}
  money(n:number|null|undefined){return n==null?'—':new Intl.NumberFormat('es-PE',{style:'currency',currency:'PEN'}).format(n);}
  name(t:Trabajador){return `${t.nombres} ${t.apellidos}`;}
  private emptyWorker():TrabajadorInput{return {tallerId:null,cargoId:null,nombres:'',apellidos:'',dni:'',telefono:'',fechaIngreso:this.hoy};}
  private emptyTarifa():TarifaInput{return {prendaId:null,operacionId:null,precioUnitario:null};}
  private message(e:any){if(e?.status===0 || e?.status===502 || e?.status===504)return 'No se pudo conectar con Spring Boot. Verifica que el backend esté encendido en el puerto 8080.';const d=e?.error; if(d&&typeof d==='object'&&!(d instanceof Blob))return [d.mensaje||d.message||`Error HTTP ${e.status}`, ...Object.entries(d.campos||{}).map(([k,v])=>`${k}: ${v}`)].join(' · ');return e?.message||'No se pudo completar la operación.';}
  private async run(action:()=>Promise<void>){if(this.busy)return;this.busy=true;this.error='';this.success='';try{await action();this.connected=true;}catch(e:any){this.error=this.message(e);if(e?.status===0||e?.status===502||e?.status===504)this.connected=false;}finally{this.busy=false;}}
  async navigate(view:View){if(this.busy)return;this.view=view;this.selectedPago=null;this.invalidatePreview();await this.refresh();}
  async refresh(){await this.run(async()=>{await this.loadView();});}
  private async loadView(){
    if(this.view==='inicio'){this.dashboard=await this.api.get<Dashboard>('dashboard');return;}
    if(this.view==='tarifas'){[this.tarifas,this.prendas,this.operaciones]=await Promise.all([this.api.get<Tarifa[]>('tarifas'),this.api.get<Catalogo[]>('catalogos/prendas'),this.api.get<Catalogo[]>('catalogos/operaciones')]);return;}
    this.trabajadores=await this.api.get<Trabajador[]>('trabajadores');
    const first=this.trabajadores[0]?.id??null, active=this.activos[0]?.id??null;
    if(this.view==='trabajadores'){[this.talleres,this.cargos]=await Promise.all([this.api.get<Catalogo[]>('catalogos/talleres'),this.api.get<Catalogo[]>('catalogos/cargos')]);if(!this.workerEdit){this.worker.tallerId??=this.talleres[0]?.id??null;this.worker.cargoId??=this.cargos[0]?.id??null;}return;}
    if(this.view==='produccion'){this.tarifas=await this.api.get<Tarifa[]>('tarifas');if(!this.activos.some(t=>t.id===this.prod.trabajadorId))this.prod.trabajadorId=active;if(!this.tarifasActivas.some(t=>t.id===this.prod.tarifaId))this.prod.tarifaId=this.tarifasActivas[0]?.id??null;this.prodFilter.trabajadorId??=first;await this.loadProducciones();}
    if(this.view==='adelantos'){if(!this.activos.some(t=>t.id===this.adel.trabajadorId))this.adel.trabajadorId=active;this.adelFilter??=first;await this.loadAdelantos();}
    if(this.view==='pagos'){this.cierre.trabajadorId??=first;this.invalidatePreview();}
    if(this.view==='boletas'){await this.loadPagos();}
  }
  resetWorker(){this.workerEdit=null;this.worker={...this.emptyWorker(),tallerId:this.talleres[0]?.id??null,cargoId:this.cargos[0]?.id??null};}
  editWorker(t:Trabajador){this.workerEdit=t.id;this.worker={tallerId:t.tallerId,cargoId:t.cargoId,nombres:t.nombres,apellidos:t.apellidos,dni:t.dni,telefono:t.telefono||'',fechaIngreso:t.fechaIngreso};}
  saveWorker(){void this.run(async()=>{const edit=this.workerEdit;const body={...this.worker,nombres:this.worker.nombres.trim(),apellidos:this.worker.apellidos.trim()};if(edit===null)await this.api.post('trabajadores',body);else await this.api.put(`trabajadores/${edit}`,body);this.resetWorker();this.success='Trabajador guardado.';this.trabajadores=await this.api.get<Trabajador[]>('trabajadores');});}
  toggleWorker(t:Trabajador){void this.run(async()=>{await this.api.patch(`trabajadores/${t.id}/estado`,{activo:!t.activo});this.success='Estado actualizado.';this.trabajadores=await this.api.get<Trabajador[]>('trabajadores');});}
  editTarifa(t:Tarifa){this.tarifaEdit=t.id;this.tarifa={prendaId:t.prendaId,operacionId:t.operacionId,precioUnitario:t.precioUnitario};}
  resetTarifa(){this.tarifaEdit=null;this.tarifa=this.emptyTarifa();}
  saveTarifa(){void this.run(async()=>{if(this.tarifaEdit===null)await this.api.post('tarifas',this.tarifa);else await this.api.put(`tarifas/${this.tarifaEdit}/precio`,{precioUnitario:this.tarifa.precioUnitario});this.resetTarifa();this.success='Tarifa guardada. Los registros anteriores conservan su precio histórico.';this.tarifas=await this.api.get<Tarifa[]>('tarifas');});}
  toggleTarifa(t:Tarifa){void this.run(async()=>{await this.api.patch(`tarifas/${t.id}/estado`,{activo:!t.activo});this.success='Estado actualizado.';this.tarifas=await this.api.get<Tarifa[]>('tarifas');});}
  private params(p:Periodo):Record<string,string|number>{if(p.trabajadorId===null)throw new Error('Selecciona un trabajador.');if(!p.desde||!p.hasta||p.desde>p.hasta)throw new Error('Revisa el intervalo de fechas.');return {trabajadorId:p.trabajadorId,desde:p.desde,hasta:p.hasta};}
  private async loadProducciones(){this.producciones=[];if(this.prodFilter.trabajadorId!==null)this.producciones=await this.api.get<Produccion[]>('producciones',this.params(this.prodFilter));}
  queryProducciones(){void this.run(()=>this.loadProducciones());}
  saveProduccion(){void this.run(async()=>{await this.api.post('producciones',this.prod);this.prodFilter={trabajadorId:this.prod.trabajadorId,desde:this.prod.fecha,hasta:this.prod.fecha};this.prod.cantidad=null;this.success='Producción registrada.';await this.loadProducciones();});}
  private async loadAdelantos(){this.adelantos=[];if(this.adelFilter!==null)this.adelantos=await this.api.get<Adelanto[]>('adelantos',{trabajadorId:this.adelFilter});}
  queryAdelantos(){void this.run(()=>this.loadAdelantos());}
  saveAdelanto(){void this.run(async()=>{await this.api.post('adelantos',this.adel);this.adelFilter=this.adel.trabajadorId;this.adel.monto=null;this.adel.motivo='';this.success='Adelanto registrado.';await this.loadAdelantos();});}
  invalidatePreview(){this.preview=null;this.previewKey='';this.confirmed=false;}
  previewPago(){this.invalidatePreview();void this.run(async()=>{const p=this.params(this.cierre);const key=JSON.stringify(this.cierre);this.preview=await this.api.get<Desglose>('pagos/preview',p);this.previewKey=key;});}
  confirmPago(){if(!this.canConfirm)return;void this.run(async()=>{const p=await this.api.post<Pago>('pagos',this.cierre);this.invalidatePreview();this.view='boletas';this.selectedPago=p;this.pagoFilter=null;this.success=`Pago #${p.id} confirmado. Boleta generada.`;await this.loadPagos();});}
  private async loadPagos(){this.pagos=[];this.pagos=await this.api.get<Pago[]>('pagos',this.pagoFilter===null?{}:{trabajadorId:this.pagoFilter});this.pagos.sort((a,b)=>b.id-a.id);}
  queryPagos(){this.selectedPago=null;void this.run(()=>this.loadPagos());}
  detail(p:Pago){void this.run(async()=>{this.selectedPago=await this.api.get<Pago>(`pagos/${p.id}`);});}
  download(p:Pago){void this.run(async()=>{const blob=await this.api.boleta(p.id);const url=URL.createObjectURL(blob);const a=document.createElement('a');a.href=url;a.download=`boleta_${p.id}.pdf`;document.body.appendChild(a);a.click();a.remove();setTimeout(()=>URL.revokeObjectURL(url),1000);this.success='Boleta descargada.';});}
  regenerate(p:Pago){void this.run(async()=>{this.selectedPago=await this.api.post<Pago>(`pagos/${p.id}/regenerar-boleta`,{});this.success='Boleta regenerada.';await this.loadPagos();});}
}
