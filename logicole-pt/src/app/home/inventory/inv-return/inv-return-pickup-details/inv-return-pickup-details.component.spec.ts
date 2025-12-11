import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {InvReturnPickupDetailsComponent} from './inv-return-pickup-details.component';
import {InvReturnService} from '../services/inv-return.service';
import {InvReturnApiService} from '../services/inv-return-api.service';
import {ToastrModule} from 'ngx-toastr';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvReturnServiceMock} from '../inv-return-final-review/inv-return-final-review.component.spec';
import {InvReturnApiServiceMock} from '../services/inv-return-api.service.mock';

describe('InvReturnPickupDetailsComponent', () => {
  let component: InvReturnPickupDetailsComponent;
  let fixture: ComponentFixture<InvReturnPickupDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
      ],
      declarations: [InvReturnPickupDetailsComponent],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        LoggerService,
        StateNavigationService,
        {provide: InvReturnService, useClass: InvReturnServiceMock, useValue: {}},
        {provide: InvReturnApiService, useClass: InvReturnApiServiceMock}
      ],
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvReturnPickupDetailsComponent);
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
