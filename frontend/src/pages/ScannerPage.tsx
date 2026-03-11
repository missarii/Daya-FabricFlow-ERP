import React, { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { ScanBarcode, Search } from 'lucide-react';
import { api } from '../api/client';
import { PageHeader } from '../components/common/PageHeader';
import { StatusBadge } from '../components/common/StatusBadge';

export const ScannerPage: React.FC = () => {
  const [params] = useSearchParams();
  const [code, setCode] = useState(params.get('code') || 'DFF-FAB-COT-001-0001');
  const [result, setResult] = useState<any>(null);
  const [err, setErr] = useState('');

  const lookup = async (target: string) => {
    if (!target.trim()) return;
    setErr('');
    try {
      const res = await api.get(`/fabric-rolls/barcode/${encodeURIComponent(target.trim())}`);
      setResult(res.data.data);
    } catch (ex: any) {
      setResult(null);
      setErr(ex.response?.data?.message || 'Barcode not found');
    }
  };

  useEffect(() => {
    if (code) lookup(code);
  }, []);

  return (
    <div className="space-y-6">
      <PageHeader title="Barcode & QR Roll Scanner" subtitle="Scan or enter a fabric roll barcode/code for instant warehouse location, QA & reservation status" />

      <div className="bg-white rounded-2xl border p-5 shadow-sm">
        <form onSubmit={(e) => { e.preventDefault(); lookup(code); }} className="flex flex-col sm:flex-row gap-3">
          <div className="relative flex-1">
            <ScanBarcode className="w-5 h-5 text-blue-600 absolute left-3.5 top-2.5" />
            <input
              value={code}
              onChange={(e) => setCode(e.target.value)}
              placeholder="Scan barcode or roll code (e.g. DFF-FAB-COT-001-0001 or ROLL-000101)"
              className="w-full pl-11 pr-4 py-2.5 text-sm border rounded-xl focus:ring-2 focus:ring-blue-600"
            />
          </div>
          <button type="submit" className="px-6 py-2.5 rounded-xl bg-blue-600 text-white text-sm font-semibold flex items-center justify-center gap-2">
            <Search className="w-4 h-4" /> Scan Lookup
          </button>
        </form>

        {err && <div className="mt-4 p-3 rounded-xl bg-rose-50 text-rose-700 text-xs font-semibold">{err}</div>}

        {result && (
          <div className="mt-6 grid grid-cols-1 lg:grid-cols-12 gap-6">
            <div className="lg:col-span-8 space-y-4">
              <div className="p-5 rounded-2xl bg-slate-50 border border-slate-200 grid grid-cols-2 sm:grid-cols-3 gap-4 text-xs">
                <div><div className="text-slate-400">Roll Code</div><div className="font-mono font-bold text-base text-blue-700">{result.roll.rollCode}</div></div>
                <div><div className="text-slate-400">Material</div><div className="font-bold text-slate-900">{result.material?.materialCode} — {result.material?.materialName}</div></div>
                <div><div className="text-slate-400">Supplier</div><div className="font-semibold">{result.supplier?.companyName || '-'}</div></div>
                <div><div className="text-slate-400">Warehouse</div><div className="font-semibold">{result.warehouse?.warehouseName}</div></div>
                <div><div className="text-slate-400">Exact Bin Location</div><div className="font-mono font-bold">{result.location?.locationCode || 'Unassigned'}</div></div>
                <div><div className="text-slate-400">Shade / Dye Lot</div><div className="font-semibold">{result.roll.shadeCode} ({result.roll.dyeLot})</div></div>
                <div><div className="text-slate-400">Available Length</div><div className="font-mono font-bold text-emerald-700 text-base">{result.roll.currentLength - result.roll.reservedLength} {result.roll.uom}</div></div>
                <div><div className="text-slate-400">Quality Status</div><StatusBadge status={result.roll.qualityStatus} /></div>
                <div><div className="text-slate-400">Stock Status</div><StatusBadge status={result.roll.stockStatus} /></div>
              </div>
            </div>
            <div className="lg:col-span-4 flex flex-col items-center justify-center p-4 border rounded-2xl bg-white">
              <img src={`/api/v1/fabric-rolls/${result.roll.id}/barcode`} alt="Barcode" className="mb-3" />
              <img src={`/api/v1/fabric-rolls/${result.roll.id}/qrcode`} alt="QR" className="w-32 h-32" />
              <span className="mt-2 font-mono text-xs text-slate-500">{result.roll.barcodeValue}</span>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
