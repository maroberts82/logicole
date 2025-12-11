import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from 'app/services/logger/logger.service';

import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ModalModule} from 'ngx-bootstrap/modal';
import {LcButtonComponent, LcMessageBox2Component, LcTextInputComponent} from '@lc-common-components';
import {LcAddNewListMessageBoxComponent} from './lc-add-new-list-message-box.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {PipesModule} from '../../../pipes/pipes.module';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {ServicesModule} from '../../../services/services.module';
import {ToastrModule} from 'ngx-toastr';
import {NgxBootstrapModule} from '../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('LcAddNewListMessageBoxComponent', () => {
  let component: LcAddNewListMessageBoxComponent;
  let fixture: ComponentFixture<LcAddNewListMessageBoxComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        ModalModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        ToastrModule.forRoot(),
        ServicesModule.forRoot(),
        NgxBootstrapModule],
      declarations: [
        LcAddNewListMessageBoxComponent,
        LcMessageBox2Component,
        LcTextInputComponent,
        LcButtonComponent],
      providers: [
        LoggerService, HttpClient, HttpHandler,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock}],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcAddNewListMessageBoxComponent);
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
