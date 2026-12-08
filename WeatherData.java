public class WeatherData {
  public float rain;
  public float windX;
  public float windY;
  public float temp;
   
  @Override
  public String toString() {
    return String.format("rain=%.2f, windX=%.2f, windY=%.2f, temp=%.2f", rain, windX, windY, temp);
  }
  
}
