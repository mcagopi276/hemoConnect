import React from 'react';
import { Circle, MapContainer, Marker, Popup, TileLayer } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { formatBloodGroup } from '../../utils/formatters';

// Fix default marker icons under Vite bundler
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
  iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
  shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
});

export function DonorLeafletMap({ centerLat = 18.5204, centerLng = 73.8567, radiusKm = 10, donors = [] }) {
  return (
    <div className="h-[460px] w-full rounded-xl overflow-hidden border border-slate-200 shadow-sm">
      <MapContainer center={[centerLat, centerLng]} zoom={12} scrollWheelZoom={true}>
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        <Circle
          center={[centerLat, centerLng]}
          radius={radiusKm * 1000}
          pathOptions={{ color: '#DC2626', fillColor: '#DC2626', fillOpacity: 0.08 }}
        />
        {donors.map((d) => (
          <Marker key={d.donorId} position={[Number(d.approxLatitude), Number(d.approxLongitude)]}>
            <Popup>
              <div className="text-xs space-y-1">
                <p className="font-bold text-red-600">
                  {formatBloodGroup(d.bloodGroup)} • {d.donorCode}
                </p>
                <p>City: {d.city}</p>
                <p>Status: {d.available ? 'Available' : 'Unavailable'}</p>
                {d.approxDistanceKm != null && <p>Approx Distance: {d.approxDistanceKm} km</p>}
                <p className="text-[10px] text-slate-500">Approximate location shown for donor privacy</p>
              </div>
            </Popup>
          </Marker>
        ))}
      </MapContainer>
    </div>
  );
}
