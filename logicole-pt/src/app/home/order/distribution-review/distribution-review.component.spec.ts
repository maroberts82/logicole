import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { DistributionReviewComponent } from './distribution-review.component';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {ViewOrderApiService} from '../view-orders/services/view-order-api.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ViewOrdersService} from '../view-orders/services/vieworders.service';
import {UtilService} from '../../../services/util.service';
import {CommonModule, CurrencyPipe} from '@angular/common';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('DistributionReviewComponent', () => {
  let component: DistributionReviewComponent;
  let fixture: ComponentFixture<DistributionReviewComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PipesModule, CommonModule, CommonComponentsModule,
        BrowserAnimationsModule,
        NavigationTestModule.forRoot(), HttpTestModule.forRoot(), ToastrModule.forRoot()],
      declarations: [ DistributionReviewComponent ],
      providers: [
        {provide: NotificationService, useClass: NotificationServiceMock},
        LoggerService, ViewOrdersService, ViewOrderApiService, UtilService, CurrencyPipe, StateNavigationService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DistributionReviewComponent);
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
