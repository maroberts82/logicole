import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DataCollectionComponent} from './data-collection.component';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {AbiCollectionManagerApiService} from '../../../services/abi-collection-manager-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {AbiCollectionManagerApiServiceMock} from '../../../services/abi-collection-manager-api.service.mock';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';

describe('DataCollectionComponent', () => {
  let component: DataCollectionComponent;
  let fixture: ComponentFixture<DataCollectionComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        DataCollectionComponent,
        LcTextInputComponent,
        LcButtonComponent
      ],
      providers: [
        {provide: AbiCollectionManagerApiService, useClass: AbiCollectionManagerApiServiceMock},
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const abiCollectionManagerApiService: AbiCollectionManagerApiService = TestBed.inject(AbiCollectionManagerApiService);
    abiCollectionManagerApiService.addOrEditMode = 'Add';
    abiCollectionManagerApiService.collectionRowBeingEdited = {};
    abiCollectionManagerApiService.selectedCollectionInfo = {
      columns: [{columnName: 'test', dataType: 'string'}],
      collectionName: 'test'
    };
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DataCollectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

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
