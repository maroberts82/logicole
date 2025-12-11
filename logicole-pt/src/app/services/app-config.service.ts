import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class AppConfigService {

  public static settings: Partial<IAppConfig> = {};

  constructor(private http: HttpClient) {
  }

  public load() {
    const jsonFile = `assets/appconfig.json`;
    return new Promise<void>((resolve, reject) => {
      this.http.get(jsonFile).toPromise().then((response: IAppConfig) => {
        AppConfigService.settings = <IAppConfig>response;
        resolve();
      }).catch((response: any) => {
        reject(`Could not load file '${jsonFile}': ${JSON.stringify(response)}`);
      });
    });
  }
}

export interface IAppConfig {
  baseApiUrl: string;
  iasEnabled: boolean;
  iasUrl: string;
  iasRedirect: string;
}
