import {AfterContentInit, Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {GenericIdUnspscMap} from '../../../../models/generic-id-unspsc-map.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {AbiTaxonomyApiService} from '../../../../../jmlfdc-admin/abi-management/services/abi-taxonomy-api.service';
import {UnspscRef} from '../../../../models/unspsc-ref.model';
import {DropDownListsApiService} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-generic-id-unspsc-map-detail',
  templateUrl: './generic-id-unspsc-map-detail.component.html'
})
export class GenericIdUnspscMapDetailComponent implements OnInit, AfterContentInit {

  @ViewChild(NgForm) public genericIdUnspscMapForm: NgForm;

  private readonly NEW_GENERIC_ID_UNSPSC_MAP_MAP = 'Add New United Nations Standard Products and Services Code (UNSPSC) Generic Drug Map Entry';
  private readonly EXISTING_GENERIC_ID_UNSPSC_MAP_MAP = 'Edit United Nations Standard Products and Services Code (UNSPSC) Generic Drug Map Entry';

  @Input() public genericIdUnspscMap: GenericIdUnspscMap = this.initGenericIdUnspscMap();
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<GenericIdUnspscMap> = new EventEmitter();
  @Output() public deleted: EventEmitter<GenericIdUnspscMap> = new EventEmitter();

  public title: string = this.EXISTING_GENERIC_ID_UNSPSC_MAP_MAP;
  public isNewGenericIdUnspscMap: boolean = true;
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
    if (!this.genericIdUnspscMap) {
      this.genericIdUnspscMap = this.initGenericIdUnspscMap();
      this.title = this.NEW_GENERIC_ID_UNSPSC_MAP_MAP;
    }

    this.taxonomyDescription = '';

  }

  public ngAfterContentInit(){
    if (this.genericIdUnspscMap && this.genericIdUnspscMap.unspscRef) {
      this.getTaxonomyLevelDetails(this.genericIdUnspscMap.unspscRef.commodityId);
    }
  }


  public setType(isNew: boolean) {
    this.isNewGenericIdUnspscMap = isNew;
    this.title = this.isNewGenericIdUnspscMap ? this.NEW_GENERIC_ID_UNSPSC_MAP_MAP : this.EXISTING_GENERIC_ID_UNSPSC_MAP_MAP;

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
    if (this.genericIdUnspscMapForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.genericIdUnspscMapForm));
    } else {
      this.saved.emit(this.genericIdUnspscMap);
    }
  }

  public delete() {
    this.deleted.emit(this.genericIdUnspscMap);
  }

  public getTaxonomyLevelDetails(unspscCode) {
    if (!this.searching) {
      this.searching = true;

      this.getTaxonomyLevels(unspscCode);
    }
    this.searching = false;
  }

  public getTaxonomyLevels(unspscCode) {
    if (unspscCode >= 10000000) {
      this.abiTaxonomyApiService.getTaxonomyLevelDetailsByUnspscCode(unspscCode).subscribe(response => {
          this.taxonomyDescription = response;
        },
        () => {
        });
    }
  }

  public initGenericIdUnspscMap(): GenericIdUnspscMap {
    const tempGenericIdUnspscMap = new GenericIdUnspscMap();
    tempGenericIdUnspscMap.unspscRef = new UnspscRef();
    return tempGenericIdUnspscMap;
  }

}
