package com.sintra.aisandbox.di

import androidx.lifecycle.viewmodel.compose.viewModel
import com.sintra.aisandbox.litert.HuggingfaceTokenizer
import com.sintra.aisandbox.litert.Tokenizer
import com.sintra.aisandbox.presentation.SpeechToTextViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::SpeechToTextViewModel)

    single<Tokenizer> {
        HuggingfaceTokenizer(
            context = get(),
            modelConfig = TODO()
        )

    }
}