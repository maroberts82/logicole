import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcFloorPlanInformationComponent} from './lc-floor-plan-information.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FileManagerService} from '../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../services/file-manager.service.mock';
import {PipesModule} from '../../../pipes/pipes.module';

describe('LcFloorPlanInformationComponent', () => {
  let component: LcFloorPlanInformationComponent;
  let fixture: ComponentFixture<LcFloorPlanInformationComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule
      ],
      declarations: [
        LcFloorPlanInformationComponent
      ],
      providers: [
        LoggerService,
        {provide: FileManagerService, useClass: FileManagerServiceMock}
      ]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcFloorPlanInformationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
