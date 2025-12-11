import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Observable, of} from 'rxjs';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {InvShippingService} from '../services/inv-shipping.service';
import {InvShipment} from '../models/inv-shipment.model';
import {InvShipper} from '../models/inv-shipper.model';
import {InvShipmentDetailsComponent} from './inv-shipment-details.component';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ProfileApiServiceMock} from '../../../../services/core/profile-api.service.mock';

export class InvShippingServiceMock {

  constructor() {
  }

  public getSelectedShipment(): InvShipment {
    return new InvShipment();
  }

  public getSelectedShipper(): InvShipper {
    return new InvShipper();
  }

  public setSelectedShipper(value: InvShipper) {
  }

  public getShipper(name: string): Observable<InvShipper> {
    return of(new InvShipper());
  }
}

describe('InvShipmentDetailsComponent', () => {
  let component: InvShipmentDetailsComponent;
  let fixture: ComponentFixture<InvShipmentDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot(), NavigationTestModule.forRoot()],
      declarations: [InvShipmentDetailsComponent],
      providers: [NotificationService,
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: InvShippingService, useClass: InvShippingServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvShipmentDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          logger.error(`${error}`);
        });
    }));
  });

});
