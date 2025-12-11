import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {InvReturn} from '../models/inv-return.model';
import {InvReturnService} from '../services/inv-return.service';
import {InvReturnCompleteComponent} from './inv-return-complete.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

export class InvReturnServiceMock {

  constructor() {
  }

  public getSelectedReturn(): InvReturn {
    return new InvReturn();
  }
}

describe('InvReturnCompleteComponent', () => {
  let component: InvReturnCompleteComponent;
  let fixture: ComponentFixture<InvReturnCompleteComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
      ],
      declarations: [InvReturnCompleteComponent],
      providers: [StateNavigationService,
        {provide: InvReturnService, useClass: InvReturnServiceMock},
      ],
      schemas: [NO_ERRORS_SCHEMA],
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvReturnCompleteComponent);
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
