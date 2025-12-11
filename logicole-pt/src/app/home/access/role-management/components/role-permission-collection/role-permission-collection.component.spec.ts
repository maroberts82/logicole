import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {RolePermissionCollectionComponent} from './role-permission-collection.component';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {PermissionCollection} from '../../models/permission-collection';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';

describe('RolePermissionCollectionComponent', () => {
  let component: RolePermissionCollectionComponent;
  let fixture: ComponentFixture<RolePermissionCollectionComponent>;
  let loggerService: LoggerService;
  let originalTimeout;

  beforeEach(function() {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function() {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [RolePermissionCollectionComponent],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        LoggerService,
        ArraySortPipePipe
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(RolePermissionCollectionComponent);
    component = fixture.componentInstance;
    component.collection = new PermissionCollection('Test', []);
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
