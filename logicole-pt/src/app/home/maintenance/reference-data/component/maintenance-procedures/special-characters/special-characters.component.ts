import {Component, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {MaintenanceProcedureApiService} from '../../../../maintenance-procedure/services/maintenance-procedure-api.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-special-characters',
  templateUrl: './special-characters.component.html'
})
export class SpecialCharactersComponent implements OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild(LcDataWrapperComponent, {static: true})
  public specialCharactersDataWrapper: LcDataWrapperComponent;
  public specialCharactersDataWrapperSettings: LcDataWrapperSettings = {
    id: 'specialCharactersDataWrapper',
    title: 'Special Characters',
    dataFields: [
      {name: 'symbol', label: 'Symbol', sortable: true, filterable: true, exportable: true},
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true}
    ]
  };

  constructor(private maintenanceProcedureApiService: MaintenanceProcedureApiService) {
  }

  public ngOnInit(): void {
    this.maintenanceProcedureApiService.getSpecialCharacters().pipe(
      takeUntil(this.destroy$)
    ).subscribe(specialCharacters => this.specialCharactersDataWrapper.populateDataList(specialCharacters));
  }

}
