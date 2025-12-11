import {ModuleWithProviders, NgModule} from '@angular/core';
import {AuthenticationService, LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {WindowService} from '../../services/window.service';
import {UtilService} from '../../services/util.service';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {LoaderService} from '../../services/loader.service';
import {AuthenticationServiceMock} from '../../services/core/authentication.service.mock';
import {NotificationServiceMock} from '../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../services/state-navigation.service.mock';
import {UtilServiceMock} from '../../services/util.service.mock';
import {PipesModule} from '../../pipes/pipes.module';
import {WindowServiceMock} from '../../services/window.service.mock';
import {StorageService} from '../../services/storage.service';

@NgModule({
  imports: [
   HttpClientTestingModule, PipesModule.forRoot()
  ],
})
export class HttpTestModule {
  public static forRoot(): ModuleWithProviders<HttpTestModule> {
    return {
      ngModule: HttpTestModule,
      providers: [
        LoggerService,
        StorageService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        LoaderService
      ]
    };
  }

}

