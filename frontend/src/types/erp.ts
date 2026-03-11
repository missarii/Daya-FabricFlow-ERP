export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
  timestamp: string;
}

export interface UserSummary {
  id: number;
  username: string;
  fullName: string;
  email: string;
  department: string;
  mfaEnabled: boolean;
  roles: string[];
  permissions: string[];
}

export interface LoginResult {
  accessToken: string;
  refreshToken: string;
  user: UserSummary;
}

export interface Supplier {
  id: number;
  supplierCode: string;
  companyName: string;
  registrationNumber?: string;
  taxId?: string;
  address?: string;
  city?: string;
  country: string;
  contactPerson?: string;
  email?: string;
  telephone?: string;
  paymentTerms?: string;
  currency: string;
  supplierCategory: string;
  leadTimeDays: number;
  approvalStatus: string;
  status: string;
}

export interface MaterialCategory {
  id: number;
  code: string;
  name: string;
  fabric: boolean;
  description?: string;
}

export interface Material {
  id: number;
  materialCode: string;
  materialName: string;
  categoryId: number;
  description?: string;
  composition?: string;
  construction?: string;
  gsm?: number;
  fabricWidth?: number;
  widthUnit?: string;
  color?: string;
  pattern?: string;
  unitOfMeasure: string;
  standardPrice: number;
  currency: string;
  minStockQty: number;
  reorderLevel: number;
  safetyStock: number;
  avgDailyUsage: number;
  rollTracked: boolean;
  status: string;
}

export interface FabricRoll {
  id: number;
  rollCode: string;
  barcodeValue: string;
  materialId: number;
  batchId?: number;
  grnLineId?: number;
  supplierId?: number;
  warehouseId: number;
  warehouseLocationId?: number;
  shadeCode?: string;
  dyeLot?: string;
  originalLength: number;
  currentLength: number;
  reservedLength: number;
  widthInches?: number;
  gsmMeasured?: number;
  uom: string;
  unitCost: number;
  qualityStatus: string;
  stockStatus: string;
  createdAt: string;
}

export interface Warehouse {
  id: number;
  warehouseCode: string;
  warehouseName: string;
  companyName: string;
  address?: string;
  city?: string;
  totalCapacity: number;
  capacityUom: string;
  status: string;
}

export interface WarehouseLocation {
  id: number;
  warehouseId: number;
  locationCode: string;
  zoneCode: string;
  aisleCode: string;
  rackCode: string;
  shelfCode: string;
  binCode: string;
  maxCapacity: number;
  occupiedQty: number;
  locationType: string;
  status: string;
}

export interface NotificationItem {
  id: number;
  category: string;
  severity: string;
  title: string;
  message: string;
  entityType?: string;
  entityId?: number;
  read: boolean;
  createdAt: string;
}
