import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';

import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {Business} from "../../../../models/business.model";
import {MergeBusinessInfo} from "../../../../models/merge-business-info.model";
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from "@lc-common-components";
import {MessageBoxConfiguration} from "@lc-app-models";

@Component({
  selector: 'lc-business-merge',
  templateUrl: './business-merge.component.html',
  styleUrls: ['./business-merge.scss']
})
export class BusinessMergeComponent implements OnInit, OnChanges {

  @ViewChild(NgForm) public businessMergeForm: NgForm;

  @Input() public businessesToMerge: any[];
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public merged: EventEmitter<MergeBusinessInfo> = new EventEmitter();
  @Output() public deleted: EventEmitter<Business> = new EventEmitter();
  @Output() public setManufacturerModeCallBack = new EventEmitter();
  public businessNames: string[] = [];
  public selectedBusinessName: string;
  public targetBusiness: Business;
  public associatedBusinessNames: string[] = [];
  public allAssociatedBusinessNames: string[] = [];
  public mergeBusinessInfo: MergeBusinessInfo;
  public mergeBusinessInfoMessage: string = "Are you sure you want to merge these businesses?"

  public title: string = 'Merge Businesses';
  public visibility: boolean = true;

  @ViewChild('businessMergeWrapper', {static: true})
  public businessMergeWrapperComponent: LcDataWrapperComponent;

  @ViewChild('mergeBusinessesMessageBox', {static: true})
  public mergeBusinessesMessageBox: LcMessageBoxComponent;
  public mergeBusinessesMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'businessMergeWrapper',
    title: 'Businesses to be Merged',
    headerButtons: [],
    dataFields: [
      { label: 'Name', name: 'businessName', sortable: true, filterable: true, exportable: true },
      { label: 'Active', name: 'isActive', sortable: true, filterable: true, exportable: true },
      { label: 'Verified', name: 'isVerified', sortable: true, filterable: true, exportable: true },
      { label: 'EDWOSB', name: 'isEconomicallyDisadvantagedWomanOwnedSmallBusiness', sortable: true, filterable: true, exportable: true },
      { label: 'HZSB', name: 'isHubzoneSmallBusiness', sortable: true, filterable: true, exportable: true },
      { label: 'Manufacturer', name: 'isManufacturer', sortable: true, filterable: true, exportable: true },
      { label: 'SDVOSB', name: 'isServiceDisabledVeteranOwnedSmallBusiness', sortable: true, filterable: true, exportable: true },
      { label: 'SB', name: 'isSmallBusiness', sortable: true, filterable: true, exportable: true },
      { label: 'SDB', name: 'isSmallDisadvantagedBusiness', sortable: true, filterable: true, exportable: true },
      { label: 'VOSB', name: 'isWomanOwnedSmallBusiness', sortable: true, filterable: true, exportable: true },
      { label: 'Associated Names', name: 'associatedBusinessNames', sortable: false, filterable: false, exportable: true },

    ],
    sortSettings: {
      sortFields: [
        { name: 'businessName', label: 'Name'},
        { name: 'isActive', label: 'Active'},
        { name: 'isVerified', label: 'Verified'},
        { name: 'isEconomicallyDisadvantagedWomanOwnedSmallBusiness', label: 'EDWOSB' },
        { name: 'isHubzoneSmallBusiness', label: 'HZSB'},
        { name: 'isManufacturer', label: 'Manufacterer'},
        { name: 'isServiceDisabledVeteranOwnedSmallBusiness', label: 'SDVOSB'},
        { name: 'isSmallBusiness', label: 'SB'},
        { name: 'isSmallDisadvantagedBusiness', label: 'SDB'},
        { name: 'isVeteranOwnedSmallBusiness', label: 'VOSB'},
        { name: 'isWomanOwnedSmallBusiness', label: 'WOSB'}

      ],
      sortDirection: '',
      defaultSortField: 'businessName'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'businessesToMerge',
      columns: [
        { fieldName: 'businessName', header: 'Name' },
        { fieldName: 'isActive', header: 'Active' },
        { fieldName: 'isVerified', header: 'Verified' },
        { fieldName: 'isEconomicallyDisadvantagedWomanOwnedSmallBusiness', header: 'EDWOSB' },
        { fieldName: 'isHubzoneSmallBusiness', header: 'HZSB'},
        { fieldName: 'isManufacturer', header: 'Manufacterer'},
        { fieldName: 'isServiceDisabledVeteranOwnedSmallBusiness', header: 'SDVOSB'},
        { fieldName: 'isSmallBusiness', header: 'SB'},
        { fieldName: 'isSmallDisadvantagedBusiness', header: 'SDB'},
        { fieldName: 'isVeteranOwnedSmallBusiness', header: 'VOSB'},
        { fieldName: 'isWomanOwnedSmallBusiness', header: 'WOSB'},
        { fieldName: 'associatedBusinessNames', header: 'Associated Names'}
      ]
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: false
  };

  constructor(private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {

  }

  public ngOnChanges(simpleChange: SimpleChanges) {
    if (simpleChange['businessesToMerge']) {
      this.businessesToMerge.sort((a, b)=> {
        if (a.itemRecordReferenceCount === b.itemRecordReferenceCount){
          const left: string = a.businessName.toString();
          const right: string = b.businessName.toString();
          return left.localeCompare(right);
        } else {
          return a.itemRecordReferenceCount > b.itemRecordReferenceCount ? -1 : 1;
        }
      })
      this.resetValues();
      this.parseMergeData();
    }
  }

  parseMergeData() {
    if (this.businessesToMerge) {
      this.businessesToMerge.forEach(business => {
        this.businessNames.push(business.businessName + ' : ' + (business.itemRecordReferenceCount ? business.itemRecordReferenceCount : 0));
        this.allAssociatedBusinessNames.push(business.businessName)
        business.associatedBusinessNames?.forEach(abn => {
          this.allAssociatedBusinessNames.push(abn)
        })
      })
      this.mergeBusinessInfo = new MergeBusinessInfo();

      if (this.utilService.isNullOrUndefined(this.associatedBusinessNames)) {
        this.associatedBusinessNames = [];
      }
    }

    this.selectedBusinessName = this.businessesToMerge[0].businessName + ' : ' + this.businessesToMerge[0].itemRecordReferenceCount;
    this.selectBusiness(this.businessesToMerge[0].businessName + ' : ' + this.businessesToMerge[0].itemRecordReferenceCount);
  }

  public selectBusiness(value: any) {
    value = value.substring(0, value.lastIndexOf(':') - 1);
    this.associatedBusinessNames = this.utilService.deepCopy(this.allAssociatedBusinessNames);

    this.targetBusiness = this.utilService.deepCopy(this.businessesToMerge.find(business => business.businessName == value))
    for (let i = this.associatedBusinessNames.length - 1; i >= 0; --i) {
      if (this.associatedBusinessNames[i] == value) {
        this.associatedBusinessNames.splice(i, 1);
      }
    }
    this.targetBusiness.associatedBusinessNames = this.utilService.deepCopy(this.associatedBusinessNames);
    this.setTargetBusinessProperties()
  }

  public setTargetBusinessProperties() {
    this.businessesToMerge.forEach(business => {
      if (business.isActive)
        this.targetBusiness.isActive = true;
      if (business.isManufacturer)
        this.targetBusiness.isManufacturer = true;
      if (business.isVerified)
        this.targetBusiness.isVerified = true;
      if (business.isSmallBusiness)
        this.targetBusiness.isSmallBusiness = true;
      if (business.isWomanOwnedSmallBusiness)
        this.targetBusiness.isWomanOwnedSmallBusiness = true;
      if (business.isEconomicallyDisadvantagedWomanOwnedSmallBusiness)
        this.targetBusiness.isEconomicallyDisadvantagedWomanOwnedSmallBusiness = true;
      if (business.isVeteranOwnedSmallBusiness)
        this.targetBusiness.isVeteranOwnedSmallBusiness = true;
      if (business.isServiceDisabledVeteranOwnedSmallBusiness)
        this.targetBusiness.isServiceDisabledVeteranOwnedSmallBusiness = true;
      if (business.isHubzoneSmallBusiness)
        this.targetBusiness.isHubzoneSmallBusiness = true;
      if (business.isSmallDisadvantagedBusiness)
        this.targetBusiness.isSmallDisadvantagedBusiness = true;
    })

    this.mergeBusinessInfo.primaryBusiness = this.targetBusiness;
    this.businessesToMerge.filter(business => business.businessName != this.mergeBusinessInfo.primaryBusiness.businessName)
      .forEach(business => this.mergeBusinessInfo.associatedIds.push(business.id));

  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.resetValues();
    this.canceled.emit('canceled');
  }

  resetValues() {
    this.businessNames = [];
    this.allAssociatedBusinessNames = [];
  }

  public confirmMergeRecords(value) {
    if (value === 'Yes') {
      if (this.businessMergeForm.invalid) {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.businessMergeForm));
      } else {
        this.merged.emit(this.mergeBusinessInfo);
      }
    } else {
    }
  }

  public submit() {
    this.mergeBusinessesMessageBox.showDialog();
  }
}
