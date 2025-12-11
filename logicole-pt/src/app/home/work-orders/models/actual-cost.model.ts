import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {CostSummary} from './cost-summary.model';

export class ActualCost {
  public actualCostId: string;
  public assetRef: AssetRef;
  public costSummary: CostSummary;
  public laborHours: number;
  public servicePerformedDate: Date;
  public costType: string;
  public isProrated: boolean;
  public isLaborCostOverride: boolean;

  // PT only
  public inEdit: boolean;
  public isMarkedForDelete: boolean;

  public backupLaborHours: number;
  public backupServicePerformedDate: Date;
  public backupCostSummary: CostSummary;
  public backupIsLaborCostOverride: boolean;
  public backupAssetRef: AssetRef;
  public backupCostType: string;

  constructor(obj?: any) {
    this.actualCostId = obj && obj.actualCostId;
    this.assetRef = obj && obj.assetRef || new AssetRef();
    this.costSummary = obj && obj.costSummary || new CostSummary();
    this.laborHours = obj?.laborHours || 0;
    this.servicePerformedDate = obj?.servicePerformedDate ? new Date(obj.servicePerformedDate) : null;
    this.costType = obj && obj.costType;
    this.isProrated = obj && obj.isProrated;
    this.isLaborCostOverride = obj && obj.isLaborCostOverride;

    // PT only
    this.inEdit = obj?.inEdit;
    this.isMarkedForDelete = obj?.isMarkedForDelete;

    this.backupLaborHours = obj?.backupLaborHours || 0;
    this.backupServicePerformedDate = obj?.backupServicePerformedDate ? new Date(obj.backupServicePerformedDate) : null;
    this.backupCostSummary = obj?.backupCostSummary ? new CostSummary(obj.backupCostSummary) : null;
    this.backupIsLaborCostOverride = obj?.backupIsLaborCostOverride;
    this.backupAssetRef = obj?.backupAssetRef ? new AssetRef(obj.backupAssetRef) : null;
    this.backupCostType = obj?.backupCostType || null;
  }

}
