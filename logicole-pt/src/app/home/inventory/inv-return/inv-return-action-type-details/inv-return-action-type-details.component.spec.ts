import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {InvReturnActionTypeDetailsComponent} from './inv-return-action-type-details.component';
import {InvReturn} from '../models/inv-return.model';
import {InvReturnService} from '../services/inv-return.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

export class InvReturnServiceMock {

  constructor() {
  }

  public getSelectedReturn(): InvReturn {
    return new InvReturn();
  }
}

describe('InvReturnActionTypeDetailsComponent', () => {
  let component: InvReturnActionTypeDetailsComponent;
  let fixture: ComponentFixture<InvReturnActionTypeDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
      ],
      declarations: [InvReturnActionTypeDetailsComponent],
      providers: [StateNavigationService,
        {provide: InvReturnService, useClass: InvReturnServiceMock, useValue: {}},
      ],
      schemas: [NO_ERRORS_SCHEMA],
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvReturnActionTypeDetailsComponent);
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
