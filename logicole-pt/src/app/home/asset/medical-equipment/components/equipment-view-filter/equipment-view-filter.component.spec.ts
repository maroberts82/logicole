import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EquipmentViewFilterComponent} from './equipment-view-filter.component';
import {LoggerService, LoginService, ProfileApiService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {HttpTestModule} from '@lc-test-modules';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ToastrModule} from 'ngx-toastr';
import {ProfileApiServiceMock} from '../../../../../services/core/profile-api.service.mock';
import {ServicesModule} from '../../../../../services/services.module';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';


describe('EquipmentViewFilterComponent', () => {
  let component: EquipmentViewFilterComponent;
  let fixture: ComponentFixture<EquipmentViewFilterComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ServicesModule.forRoot(), ToastrModule.forRoot()],
      declarations: [EquipmentViewFilterComponent],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock}
      ]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentViewFilterComponent);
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
