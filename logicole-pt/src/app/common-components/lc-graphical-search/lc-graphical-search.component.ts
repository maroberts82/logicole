import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {GraphicalSearchRecord} from './model/graphical-search-record.model';
import {Floor} from '../../home/real-property/space/models/floor.model';
import {Subject} from 'rxjs';
import {StateNavigationService} from '../../services/state-navigation.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent} from '../lc-data-wrapper/lc-data-wrapper.component';
import {LcDataWrapperSettings} from '../lc-data-wrapper/model/lc-data-wrapper-settings';
import {HttpClient, HttpHeaders} from '@angular/common/http';
import {LoaderService} from '../../services/loader.service';
import {AppConfigService} from '../../services/app-config.service';

@Component({
  selector: 'lc-graphical-search',
  templateUrl: './lc-graphical-search.component.html'
})
export class LcGraphicalSearchComponent implements OnInit, OnDestroy {

  @Input() public roomIds: Array<string> = [];
  @Input() public floorApi: string;
  @Input() public graphicalSearchApi: string;
  @Input() public legendApi: string;
  @Input() public floorPlanLayerApi: string;
  @Input() public relatedRecordsApi: string;
  @Input() public roomMetadataApi: string;

  @ViewChild('graphicalSearchSelectionWrapper')
  public graphicalSearchSelectionWrapperComponent: LcDataWrapperComponent;

  public graphicalSearchSelectionWrapperSettings: LcDataWrapperSettings = {
    id: 'graphicalSearchSelectionWrapper',
    title: 'Graphical Search Selections',
    filterSettings: {
      fields: [
        'siteRef.name',
        'facilityRef.name',
        'facilityRef.facilityNumber',
        'floorRef.identifier',
        'numberOfRooms'
      ],
      placeholder: 'Search...'
    },
    sortSettings: {
      sortFields: [
        {name: 'siteRef.name', label: 'Site Name'},
        {name: 'facilityRef.name', label: 'Facility Name'},
        {name: 'facilityRef.facilityNumber', label: 'Facility Number'},
        {name: 'floorRef.identifier', label: 'Floor Number'},
        {name: 'numberOfRooms', label: 'Number of Rooms'}
      ],
      sortDirection: '',
      defaultSortField: 'siteRef.name'
    },
    exportSettings: {
      columns: [
        {
          header: 'Site Name',
          fieldName: 'siteRef.name'
        },
        {
          header: 'Facility Name',
          fieldName: 'facilityRef.name'
        },
        {
          header: 'Facility Number',
          fieldName: 'facilityRef.facilityNumber'
        },
        {
          header: 'Floor Number',
          fieldName: 'floorRef.identifier'
        },
        {
          header: 'Number of Rooms',
          fieldName: 'numberOfRooms'
        }
      ],
      generateHeaders: true,
      fileName: 'graphicalSearchSelections',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: true
  };

  public isLoading: boolean = false;
  public graphicalSearchRecords: Array<GraphicalSearchRecord> = [];
  public floor: Floor;
  public roomNumbers: Array<string> = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private http: HttpClient,
              private loaderService: LoaderService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.loadGraphicalSearchSelections();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadGraphicalSearchSelections(): void {
    if (this.roomIds) {
      this.isLoading = true;

      const headers: HttpHeaders = new HttpHeaders();
      const options = {headers: headers};

      this.http.post(AppConfigService.settings.baseApiUrl + this.graphicalSearchApi, this.roomIds, options)
        .pipe(
          finalize(() => {
            this.loaderService.hide();
            this.isLoading = false;
          }),
          takeUntil(this.destroy$)
        ).subscribe(result => {
        this.graphicalSearchRecords = <GraphicalSearchRecord[]>result;

        if (this.graphicalSearchRecords.length === 1) {
          // If there is only one floor, select it automatically
          this.selectGraphicalSearchRecord(this.graphicalSearchRecords[0]);
        } else {
          this.graphicalSearchSelectionWrapperComponent.populateDataList(this.graphicalSearchRecords);
        }
      });
    }
  }

  public selectGraphicalSearchRecord(graphicalSpaceRecord: GraphicalSearchRecord): void {
    const headers: HttpHeaders = new HttpHeaders();
    const options = {headers: headers};

    this.http.get(AppConfigService.settings.baseApiUrl + this.floorApi + '?id=' + graphicalSpaceRecord.floorRef.id, options)
      .pipe(
        finalize(() => {
          this.loaderService.hide();
        }),
        takeUntil(this.destroy$)
      ).subscribe(result => {
      if (result) {
        this.floor = <Floor> result;
      }
    });

    this.roomNumbers = [];
    for (let i: number = 0; i < graphicalSpaceRecord.roomList.length; i++) {
      this.roomNumbers.push(graphicalSpaceRecord.roomList[i].identifier);
    }
  }

  public selectFloorPlan(): void {
    this.floor = null;
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }
}
