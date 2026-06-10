<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mapa de Estaciones Valenbisi</title>
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
    <style>
        body {
            margin: 0;
            font-family: Arial, sans-serif;
            text-align: center;
            background-color: #e8f5e9;
        }
        h1 {
            color: #2e7d32;
            font-size: 26px;
            margin: 20px 0 10px 0;
        }
        .buscador {
            margin: 10px auto;
            width: 90%;
            max-width: 500px;
        }
        .buscador input {
            width: 100%;
            padding: 10px 14px;
            font-size: 15px;
            border: 2px solid #2e7d32;
            border-radius: 6px;
            box-sizing: border-box;
        }
        #map {
            height: 550px;
            width: 90%;
            margin: 15px auto;
            border-radius: 8px;
            border: 2px solid #2e7d32;
        }
        .leyenda {
            display: flex;
            justify-content: center;
            gap: 20px;
            flex-wrap: wrap;
            margin: 10px auto 20px auto;
            font-size: 14px;
        }
        .leyenda-item {
            display: flex;
            align-items: center;
            gap: 6px;
        }
        .circulo {
            width: 16px;
            height: 16px;
            border-radius: 50%;
            display: inline-block;
            border: 2px solid rgba(0,0,0,0.3);
        }
        .contenedor-boton {
            margin: 10px auto 25px auto;
        }
        .btn-volver {
            background-color: #2e7d32;
            color: white;
            padding: 12px 28px;
            font-size: 15px;
            border: none;
            border-radius: 6px;
            cursor: pointer;
            text-decoration: none;
            display: inline-block;
        }
        .btn-volver:hover {
            background-color: #1b5e20;
        }
    </style>
</head>
<body>

    <h1>Mapa de Estaciones Valenbisi</h1>

    <div class="buscador">
        <input type="text" id="buscador-input" placeholder="Buscar estacion por direccion...">
    </div>

    <div class="leyenda">
        <div class="leyenda-item">
            <span class="circulo" style="background-color: red;"></span> Menos de 5 bicis
        </div>
        <div class="leyenda-item">
            <span class="circulo" style="background-color: orange;"></span> Entre 5 y 9 bicis
        </div>
        <div class="leyenda-item">
            <span class="circulo" style="background-color: gold;"></span> Entre 10 y 19 bicis
        </div>
        <div class="leyenda-item">
            <span class="circulo" style="background-color: green;"></span> 20 o mas bicis
        </div>
    </div>

    <div id="map"></div>

    <div class="contenedor-boton">
        <a href="index.php" class="btn-volver">&larr; Volver al listado</a>
    </div>

    <script>
        var map = L.map('map').setView([39.47, -0.37], 13);

        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
        }).addTo(map);

        function getMarkerColor(available) {
            if (available < 5) {
                return 'red';
            } else if (available < 10) {
                return 'orange';
            } else if (available < 20) {
                return 'gold';
            } else {
                return 'green';
            }
        }

        var allMarkers = [];

        fetch('data.json')
            .then(response => {
                if (!response.ok) {
                    throw new Error('Error al cargar data.json: ' + response.statusText);
                }
                return response.json();
            })
            .then(data => {
                Object.values(data).forEach(station => {
                    const { lat, lon, address, available, free, total } = station;
                    if (lat && lon) {
                        var marker = L.circleMarker([lat, lon], {
                            color: getMarkerColor(available),
                            fillColor: getMarkerColor(available),
                            radius: 9,
                            fillOpacity: 0.85,
                            weight: 2
                        })
                        .addTo(map)
                        .bindPopup(
                            '<strong>' + address + '</strong><br>' +
                            '<b>Disponibles:</b> ' + available + '<br>' +
                            '<b>Libres:</b> ' + free + '<br>' +
                            '<b>Total:</b> ' + total
                        );
                        allMarkers.push({ marker: marker, address: address.toLowerCase() });
                    }
                });
            })
            .catch(error => {
                console.error('Error cargando los datos:', error);
                alert('No se ha podido cargar data.json. Carga index.php primero para generar el archivo.');
            });

        document.getElementById('buscador-input').addEventListener('input', function () {
            var texto = this.value.toLowerCase();
            allMarkers.forEach(function (item) {
                if (item.address.includes(texto)) {
                    item.marker.addTo(map);
                } else {
                    map.removeLayer(item.marker);
                }
            });
        });
    </script>

</body>
</html>
