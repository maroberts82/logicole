import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {SearchAndReplaceUtilityComponent} from './search-and-replace-utility.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcDataWrapperComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {AbiSearchAndReplaceManagementApiService} from '../../../services/abi-search-and-replace-management-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {AbiSearchAndReplaceManagementApiServiceMock} from '../../../services/abi-search-and-replace-management-api.service.mock';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';

describe('SearchAndReplaceUtilityComponent', () => {
  let component: SearchAndReplaceUtilityComponent;
  let fixture: ComponentFixture<SearchAndReplaceUtilityComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        SearchAndReplaceUtilityComponent,
        LcSelectInputComponent,
        LcTextInputComponent,
        LcSwitchComponent,
        LcButtonComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AbiSearchAndReplaceManagementApiService, useClass: AbiSearchAndReplaceManagementApiServiceMock},

        {provide: NotificationService, useClass: NotificationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SearchAndReplaceUtilityComponent);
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
