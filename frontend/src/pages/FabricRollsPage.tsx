import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { QrCode, History } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';
import { FabricRoll, Material } from '../types/erp';

export const FabricRollsPage: React.FC = () => {
  const [trace, setTrace] = useState<any>(null);
  const [barcodeModal, setBarcodeModal] = useState<FabricRoll | null>(null);

  const { data: rolls = [] } = useQuery<FabricRoll[]>({ queryKey: ['rolls'], queryFn: async () => (await api.get('/fabric-rolls')).data.data });
  const { data: materials = [] } = useQuery<Material[]>({ queryKey: ['materials'], queryFn: async () => (await api.get('/materials')).data.data });
  const matMap = Object.fromEntries(materials.map((m) => [m.id, m]));

  const openHistory = async (id: number) => {
    const res = await api.get(`/fabric-rolls/${id}/history`);
    setTrace(res.data.data);
  };

  return (
    <div className="space-y-6">
      <PageHeader title="Fabric Roll Registry & Traceability" subtitle="Individual physical fabric rolls with dye shades, barcode labels & supplier-to-production lineage" />

      <div className="bg-white rounded-2xl border p-4 shadow-sm overflow-x-auto">
        <table className="w-full text-xs">
          <thead>
            <tr className="border-b text-slate-400 text-left">
              <th className="py-2.5">Roll Code</th><th className="py-2.5">Barcode</th><th className="py-2.5">Material</th>
              <th className="py-2.5">Shade / Lot</th><th className="py-2.5 text-right">Length (Avail / Orig)</th>
              <th className="py-2.5">QA Status</th><th className="py-2.5">Stock Status</th><th className="py-2.5 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y">
            {rolls.map((r) => (
              <tr key={r.id} className="hover:bg-slate-50">
                <td className="py-3 font-mono font-bold text-blue-700">{r.rollCode}</td>
                <td className="py-3 font-mono text-slate-600">{r.barcodeValue}</td>
                <td className="py-3 font-semibold">{matMap[r.materialId]?.materialCode || r.materialId}</td>
                <td className="py-3"><span className="px-2 py-0.5 rounded bg-indigo-50 text-indigo-700 font-semibold">{r.shadeCode}</span> <span className="text-slate-400">{r.dyeLot}</span></td>
                <td className="py-3 text-right font-mono">{r.currentLength - r.reservedLength} / {r.originalLength} {r.uom}</td>
                <td className="py-3"><StatusBadge status={r.qualityStatus} /></td>
                <td className="py-3"><StatusBadge status={r.stockStatus} /></td>
                <td className="py-3 text-right space-x-1.5">
                  <button onClick={() => setBarcodeModal(r)} className="px-2.5 py-1 rounded-lg bg-slate-100 text-slate-700 font-semibold inline-flex items-center gap-1">
                    <QrCode className="w-3.5 h-3.5" /> Label
                  </button>
                  <button onClick={() => openHistory(r.id)} className="px-2.5 py-1 rounded-lg bg-blue-50 text-blue-700 font-semibold inline-flex items-center gap-1">
                    <History className="w-3.5 h-3.5" /> Trace
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {barcodeModal && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 space-y-4 text-center shadow-xl">
            <h3 className="text-base font-bold">{barcodeModal.rollCode}</h3>
            <p className="text-xs text-slate-500">Shade: {barcodeModal.shadeCode} • {barcodeModal.currentLength} {barcodeModal.uom}</p>
            <img src={`/api/v1/fabric-rolls/${barcodeModal.id}/barcode`} alt="Code128 Barcode" className="mx-auto border rounded-xl p-2 bg-white" />
            <img src={`/api/v1/fabric-rolls/${barcodeModal.id}/qrcode`} alt="QR Code" className="mx-auto w-36 h-36 border rounded-xl p-2 bg-white" />
            <div className="font-mono text-xs text-slate-600">{barcodeModal.barcodeValue}</div>
            <button onClick={() => setBarcodeModal(null)} className="px-4 py-2 rounded-xl bg-slate-900 text-white text-xs font-semibold">Close</button>
          </div>
        </div>
      )}

      {trace && (
        <div className="fixed inset-0 z-50 bg-slate-900/50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl max-w-xl w-full p-6 space-y-4 shadow-xl text-xs">
            <h3 className="text-base font-bold">End-to-End Roll Traceability — {trace.roll.rollCode}</h3>
            <div className="grid grid-cols-2 gap-3 bg-slate-50 p-4 rounded-xl">
              <div><span className="text-slate-400">Material:</span> <b>{trace.material?.materialName}</b></div>
              <div><span className="text-slate-400">Supplier:</span> <b>{trace.supplier?.companyName || '-'}</b></div>
              <div><span className="text-slate-400">Warehouse:</span> <b>{trace.warehouse?.warehouseName}</b></div>
              <div><span className="text-slate-400">Location Bin:</span> <b>{trace.location?.locationCode || 'Receiving / Staging'}</b></div>
              <div><span className="text-slate-400">Shade / Dye Lot:</span> <b>{trace.roll.shadeCode} / {trace.roll.dyeLot}</b></div>
              <div><span className="text-slate-400">QA / Stock:</span> <StatusBadge status={trace.roll.qualityStatus} /></div>
            </div>
            <div>
              <div className="font-bold mb-1.5">Quality Inspection History ({trace.inspections?.length || 0})</div>
              {trace.inspections?.map((i: any) => (
                <div key={i.id} className="p-2 border rounded-lg mb-1 flex justify-between">
                  <span>{i.inspectionNumber} (Width: {i.measuredWidth}", GSM: {i.measuredGsm})</span>
                  <StatusBadge status={i.result} />
                </div>
              ))}
            </div>
            <div className="flex justify-end">
              <button onClick={() => setTrace(null)} className="px-4 py-2 rounded-xl bg-slate-900 text-white font-semibold">Close</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
