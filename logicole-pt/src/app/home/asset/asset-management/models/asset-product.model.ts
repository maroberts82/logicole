import {Specifications} from './specifications.model';
import {AssemblyCategoryRef} from '../../maintenance-procedures/models/assembly-category-ref.model';
import {NomenclatureRef} from '../../classification/nomenclature/models/nomenclature-ref.model';
import {ManufacturerRef} from '../../classification/manufacturer/models/manufacturer-ref.model';
import {RiskFactor} from './risk-factor.model';
import {Capacity} from './capacity.model';
import {CommodityClass} from '../../../catalog/models/commodity-class.model';

export class AssetProduct {
  public assemblyCategoryRef: AssemblyCategoryRef = new AssemblyCategoryRef();
  public capacity: Capacity = new Capacity();
  public catalogNumber: string = '';
  public commodityClass: CommodityClass;
  // public commonModelRef: CommonModelRef = new CommonModelRef();
  public enterpriseProductId: string = '';
  public lifeExpectancyInYears: number = 0;  // Also in Condition Information
  public manufacturerRef: ManufacturerRef = new ManufacturerRef();
  public modelNumber: string = '';
  public nomenclatureRef: NomenclatureRef = new  NomenclatureRef();  // Also in Asset
  public riskFactor: RiskFactor;
  public specifications: Array<Specifications> = [];  // Also in Features

}
