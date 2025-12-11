import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {ViewPortComponent} from './view-port.component';
import {FormsModule} from '@angular/forms';
import {PxPipe} from '../help-center/px.pipe';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';

describe('ViewPortComponent', () => {
  let component: ViewPortComponent;
  let fixture: ComponentFixture<ViewPortComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
      ],
      declarations: [ViewPortComponent, PxPipe],
      providers: [
        LoggerService,
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ViewPortComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });

});
