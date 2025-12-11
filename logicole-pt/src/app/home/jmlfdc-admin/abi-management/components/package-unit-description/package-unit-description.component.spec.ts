import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PackageUnitDescriptionComponent} from './package-unit-description.component';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {AbiUtilityApiServiceMock} from '../../services/abi-utility-api.service.mock';

describe('PackageUnitDescriptionComponent', () => {
  let component: PackageUnitDescriptionComponent;
  let fixture: ComponentFixture<PackageUnitDescriptionComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [PackageUnitDescriptionComponent],
      providers: [
        LoggerService,
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PackageUnitDescriptionComponent);
    component = fixture.componentInstance;
    component.text = 'test';
    component.quantity = 1;
    component.packagingList = [];
    component.packaging = [];
    component.packageUnitDescriptionId = 'test';
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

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
