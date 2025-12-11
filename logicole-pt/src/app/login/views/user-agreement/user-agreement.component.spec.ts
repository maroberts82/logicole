import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {UserAgreementComponent} from './user-agreement.component';
import {LoggerService} from '@lc-services/*';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CommonComponentsModule} from '@lc-common-components';

describe('UserAgreementComponent', () => {
  let component: UserAgreementComponent;
  let fixture: ComponentFixture<UserAgreementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot()],
      declarations: [UserAgreementComponent],
      providers: [LoggerService]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UserAgreementComponent);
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
        loggerService.error(`${error}`);
      });
  }));
});
