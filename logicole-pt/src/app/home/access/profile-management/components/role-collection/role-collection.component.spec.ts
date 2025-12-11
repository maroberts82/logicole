import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RoleCollectionComponent} from './role-collection.component';
import {FormsModule} from '@angular/forms';
import {HttpClientModule} from '@angular/common/http';
import {NavigationTestModule} from '@lc-test-modules';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {ToastrModule} from 'ngx-toastr';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {RoleCollection} from '../../models/role-collection';
import {LoggerService} from '@lc-logger-service';

describe('RoleCollectionComponent', () => {
  let component: RoleCollectionComponent;
  let fixture: ComponentFixture<RoleCollectionComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule,
        FormsModule,
        HttpClientModule,
        NavigationTestModule.forRoot(),
        BsDatepickerModule,
        ToastrModule.forRoot(),
      ],
      declarations: [RoleCollectionComponent],
      providers: [
        LoggerService
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(RoleCollectionComponent);
    component = fixture.componentInstance;
    component.collection = new RoleCollection('test', []);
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
        loggerService.error(`${error}`);
      });
  }));
});
