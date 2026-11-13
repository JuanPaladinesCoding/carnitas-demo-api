import json
import sys
import urllib.request

BASE = sys.argv[1]


def call(method, path, body=None, token=None, headers=None):
    req = urllib.request.Request(BASE + path, data=json.dumps(body).encode() if body is not None else None, method=method)
    req.add_header('Content-Type', 'application/json')
    if token:
        req.add_header('Authorization', 'Bearer ' + token)
    for k, v in (headers or {}).items():
        req.add_header(k, v)
    with urllib.request.urlopen(req) as r:
        raw = r.read().decode()
        return json.loads(raw) if raw else None


admin = call('POST', '/api/auth/login', {'correo': 'admin@demo.ec', 'contrasena': 'Demo12345'})['token']

CATALOGO = {
    ('Res', 'Cortes de res de ganado costeño, madurados en cámara.'): [
        ('Lomo fino', 'RES-LOMO', 'LIBRA', 3.90, 6.50, 24, 5, True, 0, 'Corte magro y tierno, ideal para medallones.'),
        ('Costilla de res', 'RES-COST', 'LIBRA', 2.10, 3.60, 30, 8, True, 0, 'Para caldo de costilla o a la parrilla.'),
        ('Pulpa negra', 'RES-PULN', 'LIBRA', 2.80, 4.40, 4, 6, True, 0, 'Para seco de carne y estofados.'),
        ('Carne molida especial', 'RES-MOLE', 'LIBRA', 2.40, 3.95, 18, 6, False, 0, 'Molida del día, 90% magra.'),
    ],
    ('Cerdo', 'Cerdo fresco de granjas de El Oro.'): [
        ('Chuleta de cerdo', 'CER-CHUL', 'LIBRA', 1.90, 3.25, 22, 6, True, 0, 'Chuleta con hueso, corte grueso o fino.'),
        ('Costilla BBQ', 'CER-COST', 'LIBRA', 2.20, 3.80, 15, 5, True, 0, 'Costilla carnuda para horno o parrilla.'),
        ('Pierna para hornado', 'CER-PIER', 'LIBRA', 1.80, 2.95, 40, 10, False, 0, 'Pierna entera o por libras para hornado.'),
    ],
    ('Pollo', 'Pollo criollo y de granja, entregado el mismo día.'): [
        ('Pechuga de pollo', 'POL-PECH', 'LIBRA', 1.40, 2.35, 35, 10, True, 0, 'Sin piel, entera o fileteada.'),
        ('Alitas de pollo', 'POL-ALIT', 'LIBRA', 1.10, 1.95, 3, 8, False, 0, 'Para freír u hornear.'),
    ],
    ('Embutidos', 'Embutidos de la casa y marcas nacionales.'): [
        ('Chorizo parrillero', 'EMB-CHOR', 'UNIDAD', 0.55, 0.95, 60, 15, False, 15, 'Chorizo ahumado de la casa, 120 g.'),
        ('Salchicha de pollo (paquete)', 'EMB-SALP', 'UNIDAD', 1.60, 2.50, 25, 8, False, 15, 'Paquete de 10 unidades.'),
        ('Tocino ahumado', 'EMB-TOCI', 'LIBRA', 3.10, 4.90, 10, 4, True, 15, 'Tocino en lonjas, ahumado en leña.'),
    ],
}

productos = {}
for (cat, desc), items in CATALOGO.items():
    c = call('POST', '/api/admin/categorias', {'nombre': cat, 'descripcion': desc}, admin)
    for nombre, sku, unidad, costo, venta, stock, minimo, corte, iva, d in items:
        p = call('POST', '/api/admin/productos', {
            'categoriaId': c['id'], 'nombre': nombre, 'descripcion': d, 'sku': sku + '-001', 'tipoUnidad': unidad,
            'precioCosto': costo, 'precioVenta': venta, 'stockInicial': stock, 'stockMinimo': minimo,
            'permiteCorte': corte, 'tarifaIva': iva}, admin)
        productos[sku] = p['id']

CLIENTES = [
    ('Gabriela', 'Morán', 'gabriela@correo.ec', '0702345671', '0987112233'),
    ('Luis', 'Pacheco', 'luis@correo.ec', '0703456782', '0998223344'),
    ('Andrea', 'Vera', 'andrea@correo.ec', '0704567893', '0979334455'),
]
tokens = []
for n, a, correo, ced, tel in CLIENTES:
    call('POST', '/api/auth/registro', {'nombre': n, 'apellido': a, 'correo': correo, 'contrasena': 'Cliente123', 'telefono': tel, 'cedula': ced})
    tokens.append((n + ' ' + a, tel, call('POST', '/api/auth/login', {'correo': correo, 'contrasena': 'Cliente123'})['token']))

zona = call('GET', '/api/catalogo/zonas-envio')[0]['id']
PEDIDOS = [
    (0, [('RES-LOMO', 2, 'GRUESO'), ('EMB-CHOR', 6, None)], 'ENTREGADO'),
    (1, [('CER-PIER', 8, None)], 'ENTREGADO'),
    (2, [('POL-PECH', 3, 'FINO'), ('EMB-SALP', 2, None)], 'EN_CAMINO'),
    (0, [('RES-COST', 3, None), ('CER-CHUL', 2, 'GRUESO')], 'PREPARANDO'),
    (1, [('RES-MOLE', 2, None), ('EMB-TOCI', 1, 'FINO')], 'PENDIENTE_PESAJE'),
    (2, [('CER-COST', 4, None)], 'RECIBIDO'),
    (0, [('POL-PECH', 2, None)], 'RECIBIDO'),
]
RUTA = ['PENDIENTE_PESAJE', 'PREPARANDO', 'LISTO_PARA_ENVIO', 'EN_CAMINO', 'ENTREGADO']
for i, (ci, items, destino) in enumerate(PEDIDOS):
    nombre, tel, tok = tokens[ci]
    p = call('POST', '/api/pedidos', {
        'nombreCliente': nombre, 'telefonoCliente': tel, 'direccionEntrega': 'Cdla. Eloy Alfaro, Mz. 4 villa 12',
        'zonaEnvioId': zona, 'bloqueHorario': '10:00 - 12:00', 'metodoPago': 'EFECTIVO',
        'items': [{'productoId': productos[s], 'cantidad': q, 'grosorCorte': g} for s, q, g in items]},
        tok, {'Idempotency-Key': f'demo-{i}'})
    actual = 'RECIBIDO'
    for estado in RUTA:
        if actual == destino:
            break
        if estado != actual:
            call('PATCH', f"/api/pedidos/{p['id']}/estado", {'nuevoEstado': estado}, admin)
            actual = estado
        if estado == 'PENDIENTE_PESAJE' and destino != 'PENDIENTE_PESAJE':
            full = call('GET', f"/api/pedidos/{p['id']}", token=admin)
            pesos = [{'detalleId': d['id'], 'cantidadReal': round(float(d['cantidadSolicitada']) * 1.04, 3)}
                     for d in full['detalles'] if d['tipoUnidad'] != 'UNIDAD']
            call('POST', f"/api/pedidos/{p['id']}/pesaje", pesos, admin)
            actual = 'PREPARANDO'

call('POST', f"/api/admin/inventario/{productos['POL-ALIT']}/merma", {'cantidad': 0.8, 'motivo': 'Cadena de frío interrumpida'}, admin)
print('demo listo')
