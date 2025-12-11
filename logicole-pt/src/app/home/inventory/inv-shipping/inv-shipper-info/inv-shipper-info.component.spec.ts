import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {InvShippingService} from '../services/inv-shipping.service';
import {InvShipperInfoComponent} from './inv-shipper-info.component';
import {InvShipper} from '../models/inv-shipper.model';
import {Observable, of} from 'rxjs';
import {InvShipment} from '../models/inv-shipment.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {CommonComponentsModule} from '@lc-common-components';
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

  public getShippers(): Observable<InvShipper[]> {
    return of([]);
  }
}

describe('InvShipperInfoComponent', () => {
  let component: InvShipperInfoComponent;
  let fixture: ComponentFixture<InvShipperInfoComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule,
        HttpTestModule.forRoot(),
        ToastrModule.forRoot()
      ],
      declarations: [InvShipperInfoComponent],
      providers: [
        LoggerService,
        NotificationService,
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: InvShippingService, useClass: InvShippingServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvShipperInfoComponent);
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
