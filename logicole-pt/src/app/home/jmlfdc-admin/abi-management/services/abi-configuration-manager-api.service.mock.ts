import {of} from 'rxjs';
import {AbiConfigurationSettings} from '../models/abi-configuration-settings.model';
import {ConfigurationRecord} from '../models/configuration-record.model';

export class AbiConfigurationManagerApiServiceMock {


  public get configSettings(): AbiConfigurationSettings {
    return this.buildAbiConfigurationSettings();
  }

  public getABiConfigurationSettings() {
    return of();
  }

  public updateABiConfigurationSettings(settings: AbiConfigurationSettings) {
    return of();
  }

  private buildAbiConfigurationSettings() {
    const configRecord: ConfigurationRecord = new ConfigurationRecord();
    configRecord.defaultValue = 'test';
    configRecord.key = 'test';
    configRecord.notes = 'test';
    configRecord.rowType = 'test';
    configRecord.value = 'test';

    const abiConfigSetting: AbiConfigurationSettings = new AbiConfigurationSettings();
    abiConfigSetting.DeltaRequestRetention = configRecord;
    abiConfigSetting.GhxAutomoveIsEnabled = configRecord;
    abiConfigSetting.ScriptProAutomoveIsEnabled = configRecord;
    abiConfigSetting.StagingRequestRetention = configRecord;

    return abiConfigSetting;

  }

}


