import {Component, Input, ViewChild} from '@angular/core';
import {Crosswalk} from '../models/crosswalk.model';
import {XwFeature} from '../models/xw-feature.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {CrosswalkService} from '../crosswalk.service';

@Component({
  selector: 'lc-xw-feature-list',
  templateUrl: './xw-feature-list.component.html',
  styleUrls: ['./xw-feature-list.component.scss']
})
export class XwFeatureListComponent {

  @ViewChild('featureListWrapper', {static: true})
  public featureListWrapperComponent: LcDataWrapperComponent;
  public featureListWrapperSettings: LcDataWrapperSettings = {
    id: '',
    title: 'Feature List',
    filterSettings: {
      fields: [
        'dmlssFeature',
        'logicoleFeature'],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'dmlssFeature', label: 'DMLSS Feature'},
        {name: 'logicoleFeature', label: 'LogiCole Feature'},
      ],
      sortDirection: '',
      defaultSortField: 'dmlssFeature'
    },
    showRefresh: false,
    showExport: false
  };

  @Input() public currentXwFeature: XwFeature;
  public crosswalk: Crosswalk;
  public trackContent: any;
  public featureList: XwFeature[] = [];
  public tableBodyHt: number;

  constructor(public crosswalkService: CrosswalkService) {
  }

  @Input()
  set crosswalkModel(crosswalk: Crosswalk) {
    this.crosswalk = crosswalk;
    this.featureList = (crosswalk) ? this.crosswalk.xwFeature : [];
    if (this.featureListWrapperComponent) {
      this.featureListWrapperComponent.populateDataList(this.featureList);
    }
  }

  @Input()
  set totalPanelHt(ht: number) {
    this.tableBodyHt = (ht < 300) ? 100 : ht - 200;
  }

  public onKeyUp($event, xwFeature: XwFeature) {
    const keyboardEvent: KeyboardEvent = <KeyboardEvent>$event;
    if (keyboardEvent.key === 'Enter') {
      this.crosswalkService.setCurrentXwFeature(xwFeature)
    }

  }

  public onFeatureListDisplayUpdated(data) {
    this.featureList = data.length ? data : [];
  }
}
