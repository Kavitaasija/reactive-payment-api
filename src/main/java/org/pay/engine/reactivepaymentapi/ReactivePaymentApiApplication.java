package org.pay.engine.reactivepaymentapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

@SpringBootApplication
public class ReactivePaymentApiApplication {

  public static void main(String[] args) {
    SpringApplication.run(ReactivePaymentApiApplication.class, args);

    Flux<Integer> flux = Flux.range(1, 5)
        .subscribeOn(Schedulers.parallel())
        .map(i -> {
          System.out.println("Map1: " + i + " on thread: " + Thread.currentThread().getName());
          return i;
        })
        .publishOn(Schedulers.single())
        .map(i -> {
          System.out.println("Map2: " + i + " on thread: " + Thread.currentThread().getName());
          return i;
        });

    flux.subscribe(
        data -> System.out.println("Received: " + data + " on thread: " + Thread.currentThread().getName())
    );


    Flux.range(1, 1000)
        .limitRate(50)
        .subscribe(System.out::println);
    ;


    Flux<Integer> weatherData = Flux.range(1, 100);

    weatherData.subscribe(data -> System.out.println("Dashboard: " + data));
    weatherData.subscribe(data -> System.out.println("Mobile App: " + data));


    Flux.range(1, 100)
        .buffer(10)
        .subscribe(System.out::println);


    Flux.range(1, 100)
        .map(i -> {
          if (i == 50) {
            throw new RuntimeException("Error at 50");
          }
          return i;
        })
        .onErrorContinue((error, item) -> System.out.println("Error on: " + item))
        .subscribe(System.out::println);


    Flux.range(1, 100)
        .onBackpressureDrop()
        .subscribe(System.out::println);

    Flux.range(1, 100)
        .onBackpressureLatest()
        .subscribe(System.out::println);

    Flux<Integer> dataStream = Flux.range(1, 10);

    dataStream
        .subscribeOn(Schedulers.boundedElastic())
        .subscribe(data -> {

          System.out.println("Slow Subscriber: " + data);
          try {
            Thread.sleep(50);
          } catch (InterruptedException e) {
          }
        });

    dataStream
        .subscribeOn(Schedulers.boundedElastic())
        .subscribe(data -> System.out.println("Fast Subscriber: " + data));
    try {
      Thread.sleep(6000);
    } catch (InterruptedException e) {
      e.printStackTrace();
    }

  }

}
