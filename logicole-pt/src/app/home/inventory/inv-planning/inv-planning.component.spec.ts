import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {InvPlanningComponent} from './inv-planning.component';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {PermissionService} from '../../../services/permission.service';
import {SidePanelService} from '../../../services/side-panel.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {InventoryService} from '../services/inventory.service';
import {InventoryApiService} from '../services/inventory-api.service';
import {PipesModule} from '../../../pipes/pipes.module';

describe('InvPlanningComponent', () => {
  let component: InvPlanningComponent;
  let fixture: ComponentFixture<InvPlanningComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule,
        HttpTestModule.forRoot(),
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot(),
      ],
      declarations: [InvPlanningComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA],
      providers: [
        LoggerService,
        PermissionService,
        NotificationService,
        ProfileApiService,
        SidePanelService,
        InventoryService,
        InventoryApiService,
      ]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvPlanningComponent);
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
