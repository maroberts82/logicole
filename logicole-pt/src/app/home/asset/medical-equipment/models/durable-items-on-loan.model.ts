import {MedicalEquipmentAssetLoanRef} from './medical-equipment-asset-loan-ref.model';
import {AssetRef} from '../../asset-management/models/asset-ref.model';
import {EnterpriseSourcingRef} from 'app/home/catalog/models/enterprise-sourcing-ref.model';
import {CatalogComponent} from '../../../order/catalog/catalog-search/catalog.component';
import {CatalogRef} from 'app/home/catalog/models/catalog-ref.model';

export class DurableItemsOnLoan {
  public isRenewed: boolean;

  public quantity: number = 0;

  public id: string = '';
  public loanByName: string = '';

  public loanStartDate: Date;
  public reminderDate: Date;
  public loanEndDate: Date;

  public catalogItemSourcingRef: CatalogRef;
  public equipmentLoanRef: MedicalEquipmentAssetLoanRef;

  // PT Only:
  public isMarkedForDelete: boolean;
  public selected: boolean = false;
}
