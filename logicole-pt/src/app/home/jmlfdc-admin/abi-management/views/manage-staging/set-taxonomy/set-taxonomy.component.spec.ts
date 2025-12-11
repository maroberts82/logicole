import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {SetTaxonomyComponent} from './set-taxonomy.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiTaxonomyApiService} from '../../../services/abi-taxonomy-api.service';
import {TaxonomyDataService} from '../../../services/taxonomy-data.service';
import {AbiSelectedRowsService} from '../../../services/abi-selected-rows.service';
import {TaxonomyControlComponent} from '../../../components/taxonomy-control/taxonomy-control.component';
import {TaxonomySearchControlComponent} from '../../../components/taxonomy-control/taxonomy-search-control/taxonomy-search-control.component';
import {TaxonomyExplorerControlComponent} from '../../../components/taxonomy-control/taxonomy-explorer-control/taxonomy-explorer-control.component';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';
import {AbiTaxonomyApiServiceMock} from '../../../services/abi-taxonomy-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {TaxonomyDataServiceMock} from '../../../services/taxonomy-data.service.mock';
import {AbiStagingManagementApiServiceMock} from '../../../services/abi-staging-management-api.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {AbiUtilityApiServiceMock} from '../../../services/abi-utility-api.service.mock';

describe('SetTaxonomyComponent', () => {
  let component: SetTaxonomyComponent;
  let fixture: ComponentFixture<SetTaxonomyComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        SetTaxonomyComponent,
        TaxonomyControlComponent,
        TaxonomySearchControlComponent,
        TaxonomyExplorerControlComponent,
      ],
      providers: [
        LoggerService,
        AbiSelectedRowsService,
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: TaxonomyDataService, useClass: TaxonomyDataServiceMock},
        {provide: AbiTaxonomyApiService, useClass: AbiTaxonomyApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SetTaxonomyComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
