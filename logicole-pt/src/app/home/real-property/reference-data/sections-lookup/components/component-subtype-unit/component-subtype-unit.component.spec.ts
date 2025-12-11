import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { ComponentSubtypeUnitComponent } from './component-subtype-unit.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {HttpClientModule} from '@angular/common/http';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {LoggerService, LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {SectionsLookupService} from '../../../../services/sections-lookup.service';
import {SectionsLookupServiceMock} from '../../../../services/sections-lookup.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('ComponentSubtypeUnitComponent', () => {
  let component: ComponentSubtypeUnitComponent;
  let fixture: ComponentFixture<ComponentSubtypeUnitComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [ ComponentSubtypeUnitComponent ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SectionsLookupService, useClass: SectionsLookupServiceMock}
      ]
    })
    .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ComponentSubtypeUnitComponent);
    component = fixture.componentInstance;
    component.lookupWrapperComponent.populateDataList = function (testArray) {
    };
    component.lookupWrapperComponent.recordCount = 10;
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
