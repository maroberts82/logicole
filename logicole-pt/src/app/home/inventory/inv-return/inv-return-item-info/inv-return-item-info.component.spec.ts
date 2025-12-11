import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {InvReturnItemInfoComponent} from './inv-return-item-info.component';
import {LoggerService} from '@lc-services/*';
import {InvReturnService} from '../services/inv-return.service';
import {InvReturn} from '../models/inv-return.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

export class InvReturnServiceMock {

  constructor() {
  }

  public getSelectedReturn(): InvReturn {
    return new InvReturn();
  }
}

describe('InvReturnItemInfoComponent', () => {
  let component: InvReturnItemInfoComponent;
  let fixture: ComponentFixture<InvReturnItemInfoComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [InvReturnItemInfoComponent],
      providers: [LoggerService,
        {provide: InvReturnService, useClass: InvReturnServiceMock},
      ],
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvReturnItemInfoComponent);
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
