import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {SpaceComponent} from './space.component';
import {UIRouterModule} from '@uirouter/angular';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('SpaceComponent', () => {
  let component: SpaceComponent;
  let fixture: ComponentFixture<SpaceComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [UIRouterModule.forRoot()],
      declarations: [ SpaceComponent ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
