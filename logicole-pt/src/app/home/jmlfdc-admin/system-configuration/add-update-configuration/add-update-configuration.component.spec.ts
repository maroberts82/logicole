import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AddUpdateConfigurationComponent} from './add-update-configuration.component';
import {CommonComponentsModule} from '@lc-common-components';
import {Configuration} from '@lc-app-models';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';

describe('AddUpdateConfigurationComponent', () => {
  let component: AddUpdateConfigurationComponent;
  let fixture: ComponentFixture<AddUpdateConfigurationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [CommonComponentsModule.forRoot()],
      providers: [LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      declarations: [ AddUpdateConfigurationComponent ],
    })
    .compileComponents().then(() => {
      loggerService = TestBed.inject(LoggerService);
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddUpdateConfigurationComponent);
    component = fixture.componentInstance;
    component.selectedConfiguration = new Configuration();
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
