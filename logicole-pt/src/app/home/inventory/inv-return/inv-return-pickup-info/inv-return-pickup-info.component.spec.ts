import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {InvReturnService} from '../services/inv-return.service';
import {InvReturn} from '../models/inv-return.model';
import {InvReturnPickupInfoComponent} from './inv-return-pickup-info.component';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ProfileApiServiceMock} from '../../../../services/core/profile-api.service.mock';

export class InvReturnServiceMock {

  constructor() {
  }

  public getSelectedReturn(): InvReturn {
    const selectedReturn = new InvReturn();
    selectedReturn.returnPickup = {};
    return selectedReturn;
  }
}

describe('InvReturnPickupInfoComponent', () => {
  let component: InvReturnPickupInfoComponent;
  let fixture: ComponentFixture<InvReturnPickupInfoComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpTestModule.forRoot(),
        ToastrModule.forRoot(),
        BsDatepickerModule.forRoot(),
      ],
      declarations: [InvReturnPickupInfoComponent],
      providers: [
        LoggerService,
        NotificationService,
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: InvReturnService, useClass: InvReturnServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvReturnPickupInfoComponent);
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
