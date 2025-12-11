import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ManageDataCollectionsUtilityComponent} from './manage-data-collections-utility.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcDataWrapperComponent, LcMessageBoxComponent, LcNumberInputComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {of} from 'rxjs';
import {AbiCollectionManagerApiService} from '../../../services/abi-collection-manager-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {AuthenticationService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {AbiCollectionManagerApiServiceMock} from '../../../services/abi-collection-manager-api.service.mock';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import { PermissionService } from 'app/services/permission.service';
import { PermissionServiceMock } from 'app/services/permission.service.mock';

describe('ManageDataCollectionsUtilityComponent', () => {
  let component: ManageDataCollectionsUtilityComponent;
  let fixture: ComponentFixture<ManageDataCollectionsUtilityComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        ManageDataCollectionsUtilityComponent,
        LcSelectInputComponent,
        LcTextInputComponent,
        LcNumberInputComponent,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcMessageBoxComponent
      ],
      providers: [
        LoggerService,
        {provide: AbiCollectionManagerApiService, useClass: AbiCollectionManagerApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const abiCollectionManagerApiService = TestBed.inject(AbiCollectionManagerApiService);
    spyOn(abiCollectionManagerApiService, 'getCollectionList').and.returnValue(of(['test']));
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(ManageDataCollectionsUtilityComponent);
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
