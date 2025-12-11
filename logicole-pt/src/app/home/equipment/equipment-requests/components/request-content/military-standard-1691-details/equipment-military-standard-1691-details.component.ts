import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Transition} from '@uirouter/core';
import {MilitaryStandard1691} from '../../../../../asset/asset-management-lookup/models/military-standard-1691';
import {MilitaryStandard1691Electrical} from '../../../../../asset/asset-management-lookup/models/military-standard-1691-electrical';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';

@Component({
  selector: 'lc-equipment-military-standard-1691-details',
  templateUrl: './equipment-military-standard-1691-details.component.html'
})
export class EquipmentMilitaryStandard1691DetailsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public milStandard1691: MilitaryStandard1691 = new MilitaryStandard1691();
  public isLoading: boolean;
  public height: string;
  public width: string;
  public depth: string;
  public weight: string;

  public electricalData: MilitaryStandard1691Electrical[] = [];

  @ViewChild('electricalDataWrapper', {static: true})
  public electricalDataWrapper: LcDataWrapperComponent;
  public electricalDataWrapperSettings: LcDataWrapperSettings = {
    id: 'electricalDataWrapper',
    title: 'Electrical',
    headerButtons: [],
    dataFields: [
      {label: 'Volts', name: 'volts', filterable: true, sortable: true},
      {label: 'Phase', name: 'phase', filterable: true, sortable: true},
      {label: 'Amps', name: 'amps', filterable: true, sortable: true},
      {label: 'Watts', name: 'watts', filterable: true, sortable: true},
      {label: 'Hertz', name: 'hertz', filterable: true, sortable: true},
      {label: 'Dependent', name: 'hertzDep', filterable: true, sortable: true},
      {label: 'Switchable', name: 'hertzSwitch', filterable: true, sortable: true},
      {label: 'BTU/Hour', name: 'btuPerHour', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };

  constructor(private requestService: RequestService,
              private requestApiService: RequestApiService,
              private stateNavigationService: StateNavigationService,
              private transition: Transition) {}

  public ngOnInit() {
    if (this.transition.params()) {
      const jsn = this.transition.params().jsn;
      jsn ? this.loadDataByJsn(jsn) : this.loadData();
    } else {
      this.loadData();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadData() {
    this.isLoading = true;
    this.milStandard1691 = new MilitaryStandard1691();
    this.requestApiService.getMilitaryStandard1691ById(this.requestService.selected1691RecordId)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(responseData => {
        this.milStandard1691 = responseData;
        if (this.milStandard1691) {
          this.formatDimensions();
          this.formatElectrical();
        }
      });
  }

  private loadDataByJsn(jsn: string) {
    this.isLoading = true;
    this.milStandard1691 = new MilitaryStandard1691();
    this.requestApiService.getMilitaryStandard1691ByJsn(jsn)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(responseData => {
        this.milStandard1691 = responseData;
        if (this.milStandard1691) {
          this.formatDimensions();
          this.formatElectrical();
        }
      });
  }

  private formatDimensions() {
    this.height = this.milStandard1691.inchesHeight + ' in ' + this.milStandard1691.cenHeight + ' cm';
    this.width = this.milStandard1691.inchesWidth + ' in ' + this.milStandard1691.cenWidth + ' cm';
    this.depth = this.milStandard1691.inDepth + ' in ' + this.milStandard1691.cenDepth + ' cm';
    this.weight = this.milStandard1691.weightAv + ' lbs ' + this.milStandard1691.weightMet + ' kilo';
  }

  private formatElectrical() {
    this.electricalData = [];
    const electrical1: MilitaryStandard1691Electrical = new MilitaryStandard1691Electrical();
    electrical1.id = '1';
    electrical1.volts = this.milStandard1691.volts1;
    electrical1.phase = this.milStandard1691.phase1;
    electrical1.amps = this.milStandard1691.amps1;
    electrical1.watts = this.milStandard1691.watts1;
    electrical1.hertz = this.milStandard1691.hertz;
    electrical1.hertzDep = this.milStandard1691.hertzDep;
    electrical1.hertzSwitch = this.milStandard1691.hertzSwit;
    electrical1.btuPerHour = this.milStandard1691.btuperhour;
    this.electricalData.push(electrical1);

    const electrical2: MilitaryStandard1691Electrical = new MilitaryStandard1691Electrical();
    electrical2.id = '2';
    electrical2.volts = this.milStandard1691.volts2;
    electrical2.phase = this.milStandard1691.phase2;
    electrical2.amps = this.milStandard1691.amps2;
    electrical2.watts = this.milStandard1691.watts2;

    this.electricalData.push(electrical2);
    if (this.electricalDataWrapper) {
      this.electricalDataWrapper.populateDataList(this.electricalData);
    }
  }

  public trackById(index: number, data: MilitaryStandard1691Electrical): string {
    return data.id;
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

}
