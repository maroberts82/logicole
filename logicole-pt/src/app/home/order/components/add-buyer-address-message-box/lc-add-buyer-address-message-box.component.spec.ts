import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcAddBuyerAddressMessageBoxComponent} from './lc-add-buyer-address-message-box.component';
import {ModalModule} from 'ngx-bootstrap/modal';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {ServicesModule} from '../../../../services/services.module';
import {NgxBootstrapModule} from '../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {
  CommonComponentsModule,
  LcButtonComponent,
  LcMessageBox2Component,
  LcTextInputComponent
} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('LcAddBuyerAddressMessageBoxComponent', () => {
  let component: LcAddBuyerAddressMessageBoxComponent;
  let fixture: ComponentFixture<LcAddBuyerAddressMessageBoxComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        ModalModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        ToastrModule.forRoot(),
        ServicesModule.forRoot(),
        NgxBootstrapModule,
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot()],
      declarations: [
        LcAddBuyerAddressMessageBoxComponent,
        LcMessageBox2Component,
        LcTextInputComponent,
        LcButtonComponent],
      providers: [
        LoggerService, HttpClient, HttpHandler,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcAddBuyerAddressMessageBoxComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
