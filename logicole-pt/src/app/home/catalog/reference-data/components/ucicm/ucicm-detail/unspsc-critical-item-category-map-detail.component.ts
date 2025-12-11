import {AfterContentInit, Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {UnspscCriticalItemCategoryMap} from '../../../../models/unspsc-critical-item-category-map.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {CriticalItemCategoryRef} from '../../../../../jmlfdc-admin/abi-management/models/critical-item-category-record.model';
import {AbiTaxonomyApiService} from '../../../../../jmlfdc-admin/abi-management/services/abi-taxonomy-api.service';
import {DropDownListsApiService} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-unspsc-critical-item-category-map-detail',
  templateUrl: './unspsc-critical-item-category-map-detail.component.html'
})
export class UnspscCriticalItemCategoryMapDetailComponent implements OnInit, AfterContentInit {

  @ViewChild(NgForm) public unspscCriticalItemCategoryMapForm: NgForm;

  private readonly NEW_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP = 'Add New United Nations Standard Products and Services Code (UNSPSC) Critical Item Category Map Entry';
  private readonly EXISTING_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP = 'Edit United Nations Standard Products and Services Code (UNSPSC) Critical Item Category Map Entry';

  @Input() public unspscCriticalItemCategoryMap: UnspscCriticalItemCategoryMap = this.initUnspscCriticalItemCategoryMap();
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<UnspscCriticalItemCategoryMap> = new EventEmitter();
  @Output() public deleted: EventEmitter<UnspscCriticalItemCategoryMap> = new EventEmitter();

  public title: string = this.EXISTING_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP;
  public isNewUnspscCriticalItemCategoryMap: boolean = true;
  public visibility: boolean;
  public taxonomyDescription: any;
  public searching: boolean = false;

  constructor(
              public abiDropDownListsService: DropDownListsApiService,
              public abiTaxonomyApiService: AbiTaxonomyApiService,
              private notificationService: NotificationService,
              private utilService: UtilService
              ) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.unspscCriticalItemCategoryMap) {
      this.unspscCriticalItemCategoryMap = this.initUnspscCriticalItemCategoryMap();
      this.title = this.NEW_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP;
    }
    if (!this.unspscCriticalItemCategoryMap.criticalItemCategoryRef) {
      this.unspscCriticalItemCategoryMap.criticalItemCategoryRef = new CriticalItemCategoryRef();
    }
    this.unspscCriticalItemCategoryMap.criticalItemCategoryRef.id = '';
    this.taxonomyDescription = '';

  }

  public ngAfterContentInit(){
    this.getCriticalItemRef(this.unspscCriticalItemCategoryMap.unspscCode);
  }

  public setType(isNew: boolean) {
    this.isNewUnspscCriticalItemCategoryMap = isNew;
    this.title = this.isNewUnspscCriticalItemCategoryMap ? this.NEW_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP : this.EXISTING_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP;

    if (isNew){
      this.taxonomyDescription = '';
    }
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.unspscCriticalItemCategoryMapForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.unspscCriticalItemCategoryMapForm));
    } else {
      this.saved.emit(this.unspscCriticalItemCategoryMap);
    }
  }

  public delete() {
    this.deleted.emit(this.unspscCriticalItemCategoryMap);
  }

  public setCriticalItemRef(value) {
    if (!!this.unspscCriticalItemCategoryMap &&
      !!this.unspscCriticalItemCategoryMap.criticalItemCategoryRef &&
      !!this.unspscCriticalItemCategoryMap.criticalItemCategoryRef.id &&
      !(this.unspscCriticalItemCategoryMap.criticalItemCategoryRef.id === value)){

    } else if (!value || typeof value !== 'string') {
    //  this.unspscCriticalItemCategoryMap.criticalItemCategoryRef = new CriticalItemCategoryRef();
    } else if (typeof value === 'string') {
      for (let i: number = 0; i < this.abiDropDownListsService.criticalItemCategoryList.length; i++) {
        if (this.abiDropDownListsService.criticalItemCategoryList[i].value === value) {

          this.unspscCriticalItemCategoryMap.criticalItemCategoryRef.id = value;
          this.unspscCriticalItemCategoryMap.criticalItemCategoryRef.name = this.abiDropDownListsService.criticalItemCategoryList[i].text;
          break;
        }
      }
    }
  }

  public getCriticalItemRef(unspscCode) {
    if (!this.searching && typeof unspscCode === 'number') {
      this.searching = true;

      this.getTaxonomyLevels(unspscCode);
    }
    this.searching = false;
  }

  public getTaxonomyLevels(unspscCode) {
    if (typeof unspscCode === 'number' && unspscCode >= 10000000) {
      this.abiTaxonomyApiService.getTaxonomyLevelDetailsByUnspscCode(unspscCode).subscribe(response => {
          this.taxonomyDescription = response;
        },
        () => {
        });
    }
  }

  public initUnspscCriticalItemCategoryMap(): UnspscCriticalItemCategoryMap {
    const tempUnspscCriticalItemCategoryMap = new UnspscCriticalItemCategoryMap();
    tempUnspscCriticalItemCategoryMap.criticalItemCategoryRef = new CriticalItemCategoryRef();
    return tempUnspscCriticalItemCategoryMap;
  }

}
