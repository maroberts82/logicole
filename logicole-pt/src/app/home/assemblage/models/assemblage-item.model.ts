import {AssemblageRef} from './assemblage-ref.model';
import {AuthoritativeAssemblageProductRef} from './authoritative-assemblage-product-ref.model';
import {CriticalRef} from './critical-ref.model';
import {ItemRef} from '../../catalog/models/item-ref.model';
import {DeferredRef} from './deferred-ref.model';
import {CatalogRef} from '../../catalog/models/catalog-ref.model';
import {CommingledRef} from './commingled-ref.model';
import {ChangeLog} from './change-log.model';
import {CommodityCodeRef} from '../../catalog/models/commodity-code-ref.model';
import {AssemblageItemRef} from './assemblage-item-ref.model';

export class AssemblageItem{
  public id: string = '';
  public assemblageRef: AssemblageRef;
  public authoritativeAssemblageProductRef: AuthoritativeAssemblageProductRef;
  public minimumQuantityAllowance: number;
  public previousQuantityAllowance: number;
  public itemRef: ItemRef;
  public isCommingled: boolean = false;
  public commingledRef: CommingledRef;
  public commingledNote: string;
  public commingledQuantity: number;
  public isCritical: boolean = false;
  public criticalRef: CriticalRef;
  public criticalNote: string;
  public criticalQuantity: number;
  public isDeferred: boolean = false;
  public deferredRef: DeferredRef;
  public deferredNote: string;
  public deferredQuantity: number;
  public catalogRef: CatalogRef;
  public onHandQuantity: number;
  public primeSubType: string;
  public endSupportItemRelationships: string;
  public commodityCodeRef: CommodityCodeRef;
  public primeItemRef: AssemblageItemRef;
  public primeRatio: number;
  public subRatio: number;
  public endItemRef: AssemblageItemRef[] = [];
  public supportItemRef: AssemblageItemRef[] = [];
  public currentEdit: string;
  public expirationType: string;

  public changeLog: ChangeLog[] = [];

  // PT only
  public dueInQuantity: number;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.assemblageRef = obj && obj.assemblageRef || '';
    this.authoritativeAssemblageProductRef = obj && obj.authoritativeAssemblageProductRef || '';
    this.minimumQuantityAllowance = obj && obj.minimumQuantityAllowance || 0;
    this.previousQuantityAllowance = obj && obj.previousQuantityAllowance || '';
    this.itemRef = obj && obj.itemRef || '';
    this.isCommingled = obj && obj.isCommingled || false;
    this.commingledRef = obj && obj.commingledRef || new CommingledRef();
    this.primeItemRef = obj && obj.primeItemRef || new AssemblageItemRef();
    this.commingledNote = obj && obj.commingledNote || '';
    this.commingledQuantity = obj && obj.commingledQuantity || '';
    this.isCritical = obj && obj.isCritical || '';
    this.criticalRef = obj && obj.criticalRef || new CriticalRef();
    this.criticalNote = obj && obj.criticalNote || '';
    this.criticalQuantity = obj && obj.criticalQuantity || '';
    this.isDeferred = obj && obj.isDeferred || '';
    this.deferredRef = obj && obj.deferredRef || new DeferredRef();
    this.deferredNote = obj && obj.deferredNote || '';
    this.deferredQuantity = obj && obj.deferredQuantity || '';
    this.onHandQuantity = obj && obj.onHandQuantity || 0;
    this.catalogRef = obj && obj.catalogRef || new CatalogRef();
    this.primeSubType = obj && obj.primeSubType || '';
    this.primeRatio = obj && obj.primeRatio || 0;
    this.subRatio = obj && obj.subRatio || 0;
    this.endSupportItemRelationships = obj && obj.endSupportItemRelationships || '';
    this.commodityCodeRef = obj && obj.commodityCodeRef || new CommodityCodeRef();
    this.endItemRef = obj && obj.endItemRef || [];
    this.supportItemRef = obj && obj.supportItemRef || [];
    this.dueInQuantity = obj && obj.dueInQuantity || 0;
    this.expirationType = obj && obj.expirationType || '';


    if (obj && obj.changeLog) {
      this.changeLog = [];
      for (let i = 0; i < obj.changeLog.length; i++) {
        this.changeLog.push(obj.changeLog[i]);
      }
    } else {
      this.changeLog = [];
    }
  }

  public getRef(): AssemblageItemRef {
    const newItemRef = new AssemblageItemRef();
    newItemRef.id = this.id;
    newItemRef.minimumQuantityAllowance = this.minimumQuantityAllowance;
    newItemRef.isCommingled = this.isCommingled;
    newItemRef.commodityCodeRef = this.commodityCodeRef;
    newItemRef.expirationType = this.expirationType;
    return newItemRef;
  }
}
