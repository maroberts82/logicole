import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService, NotificationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {UpdateSellerInOffersComponent} from './update-seller-in-offers.component';
import {UpdateSellerInOffersPipe} from './pipes/update-seller-in-offers.pipe';
import {PipesModule} from '../../../pipes/pipes.module';
import {UpdateSellerInOffersApiService} from './services/update-seller-in-offers-api.service';
import {UpdateSellerInOffersApiServiceMock} from './services/update-seller-in-offers-api.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';

describe('UpdateSellerInOffersComponent', () => {
  let component: UpdateSellerInOffersComponent;
  let fixture: ComponentFixture<UpdateSellerInOffersComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule,
        PipesModule],
      declarations: [UpdateSellerInOffersComponent, UpdateSellerInOffersPipe],
      providers: [LoggerService, FilterOnPipe,
        {provide: UpdateSellerInOffersApiService, useClass: UpdateSellerInOffersApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UpdateSellerInOffersComponent);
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
