import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceBulkUpdateHazardsComponent} from './space-bulk-update-hazards.component';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {SpaceService} from '../../../../services/space.service';
import {SpaceServiceMock} from '../../../../services/space.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {SpaceBulkUpdateServiceMock} from '../../../../services/space-bulk-update.service.mock';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';

describe('SpaceBulkUpdateHazardsComponent', () => {
  let component: SpaceBulkUpdateHazardsComponent;
  let fixture: ComponentFixture<SpaceBulkUpdateHazardsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot()
      ],
      declarations: [SpaceBulkUpdateHazardsComponent],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: SpaceBulkUpdateService, useClass: SpaceBulkUpdateServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceBulkUpdateHazardsComponent);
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
